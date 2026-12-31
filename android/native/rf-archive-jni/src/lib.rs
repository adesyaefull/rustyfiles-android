use std::cell::RefCell;
use std::path::Path;

use jni::objects::{JClass, JObject, JString, JValue};
use jni::sys::{jlong, jstring};
use jni::{JNIEnv, JavaVM};
use serde_json::json;

fn java_string(env: &mut JNIEnv<'_>, value: String) -> jstring {
    match env.new_string(value) {
        Ok(string) => string.into_raw(),
        Err(error) => {
            let _ = env.throw_new(
                "java/lang/IllegalStateException",
                format!("Could not return archive result: {error}"),
            );
            std::ptr::null_mut()
        }
    }
}

fn read_string(env: &mut JNIEnv<'_>, value: &JString<'_>) -> Result<String, String> {
    env.get_string(value)
        .map(String::from)
        .map_err(|error| error.to_string())
}

fn error_response(error: impl std::fmt::Display) -> String {
    json!({ "ok": false, "error": error.to_string() }).to_string()
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_gelenmedya_rustyfiles_android_NativeArchive_nativeList(
    mut env: JNIEnv<'_>,
    _class: JClass<'_>,
    path: JString<'_>,
) -> jstring {
    let response = match read_string(&mut env, &path) {
        Ok(path) => match rf_archive::list(Path::new(&path)) {
            Ok(entries) => json!({
                "ok": true,
                "entries": entries.into_iter().map(|entry| json!({
                    "path": entry.path,
                    "size": entry.size,
                    "directory": entry.is_dir,
                    "modified": entry.modified_ms,
                    "encrypted": entry.encrypted,
                    "link": entry.is_link
                })).collect::<Vec<_>>()
            })
            .to_string(),
            Err(error) => error_response(error),
        },
        Err(error) => error_response(error),
    };
    java_string(&mut env, response)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_gelenmedya_rustyfiles_android_NativeArchive_nativeExtract(
    mut env: JNIEnv<'_>,
    _class: JClass<'_>,
    archive_path: JString<'_>,
    destination_path: JString<'_>,
    member_path: JString<'_>,
    progress_listener: JObject<'_>,
    cancellation: JObject<'_>,
) -> jstring {
    let response = match extract(
        &mut env,
        &archive_path,
        &destination_path,
        &member_path,
        progress_listener,
        cancellation,
    ) {
        Ok(response) => response,
        Err(error) => error_response(error),
    };
    java_string(&mut env, response)
}

fn extract(
    env: &mut JNIEnv<'_>,
    archive_path: &JString<'_>,
    destination_path: &JString<'_>,
    member_path: &JString<'_>,
    progress_listener: JObject<'_>,
    cancellation: JObject<'_>,
) -> Result<String, String> {
    let archive_path = read_string(env, archive_path)?;
    let destination_path = read_string(env, destination_path)?;
    let member_path = read_string(env, member_path)?;
    let java_vm = env.get_java_vm().map_err(|error| error.to_string())?;
    let progress_listener = env
        .new_global_ref(progress_listener)
        .map_err(|error| error.to_string())?;
    let cancellation = env
        .new_global_ref(cancellation)
        .map_err(|error| error.to_string())?;
    let callback_error = RefCell::new(None::<String>);

    let mut progress = |report: rf_archive::Progress| {
        let result = call_progress(&java_vm, &progress_listener, report);
        if let Err(error) = result {
            *callback_error.borrow_mut() = Some(error);
        }
    };
    let is_cancelled = || match call_cancelled(&java_vm, &cancellation) {
        Ok(value) => value,
        Err(error) => {
            *callback_error.borrow_mut() = Some(error);
            true
        }
    };

    let options = rf_archive::Options {
        only: if member_path.is_empty() {
            Vec::new()
        } else {
            vec![member_path]
        },
        ..rf_archive::Options::default()
    };
    let result = rf_archive::extract_with(
        Path::new(&archive_path),
        Path::new(&destination_path),
        &options,
        &mut progress,
        &is_cancelled,
    )
    .map_err(|error| error.to_string());
    if let Some(error) = callback_error.into_inner() {
        return Err(format!("Android extraction callback failed: {error}"));
    }
    let stats = result?;
    Ok(json!({
        "ok": true,
        "files": stats.files,
        "directories": stats.dirs,
        "bytes": stats.bytes,
        "renamed": stats.renamed,
        "skipped": stats.skipped
    })
    .to_string())
}

fn call_progress(
    java_vm: &JavaVM,
    listener: &jni::objects::GlobalRef,
    report: rf_archive::Progress,
) -> Result<(), String> {
    let mut env = java_vm
        .attach_current_thread()
        .map_err(|error| error.to_string())?;
    let current = env
        .new_string(report.current)
        .map_err(|error| error.to_string())?;
    env.call_method(
        listener.as_obj(),
        "onProgress",
        "(JJLjava/lang/String;)V",
        &[
            JValue::Long(report.done_bytes as jlong),
            JValue::Long(report.total_bytes as jlong),
            JValue::Object(current.as_ref()),
        ],
    )
    .map(|_| ())
    .map_err(|error| error.to_string())
}

fn call_cancelled(
    java_vm: &JavaVM,
    cancellation: &jni::objects::GlobalRef,
) -> Result<bool, String> {
    let mut env = java_vm
        .attach_current_thread()
        .map_err(|error| error.to_string())?;
    env.call_method(cancellation.as_obj(), "get", "()Z", &[])
        .and_then(|value| value.z())
        .map_err(|error| error.to_string())
}
