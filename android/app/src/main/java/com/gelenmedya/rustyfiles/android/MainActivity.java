package com.gelenmedya.rustyfiles.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.graphics.pdf.PdfRenderer;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.MediaPlayer;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Xml;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.nio.charset.Charset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

public final class MainActivity extends Activity {
    private static final int REQUEST_STORAGE_PERMISSION = 2;
    private static final int REQUEST_BACKGROUND_IMAGE = 3;
    private static final int REQUEST_VOICE_SEARCH = 4;
    private static final int REQUEST_AUDIO_NOTIFICATIONS = 5;
    private static final int TEXT_PREVIEW_LIMIT_BYTES = 4 * 1024 * 1024;
    private static final String APP_BACKGROUND_MODE = "app_background_mode";
    private static final String APP_BACKGROUND_COLOR = "app_background_color";
    private static final String APP_BACKGROUND_IMAGE_URI = "app_background_image_uri";
    private static final String BACKGROUND_MODE_HYPERGLASS = "hyperglass";
    private static final String BACKGROUND_MODE_COLOR = "color";
    private static final String BACKGROUND_MODE_IMAGE = "image";
    private static final int MAX_GLOBAL_SEARCH_RESULTS = 5000;
    private static final String DIRECTORY_MIME_TYPE = "vnd.android.document/directory";
    private static final String BOOKMARKS = "bookmarks";
    private static final String BOOKMARKED_FILES = "bookmarked_files";
    private static final String RECENT_FILES = "recent_files";
    private static final String OFFICE_DOCUMENT_EXTENSIONS =
        "|docx|odt|pptx|xlsx|ods|odp|";
    private static final String TEXT_EXTENSIONS =
        "|txt|md|markdown|log|ini|cfg|conf|toml|yaml|yml|json|jsonc|json5|xml|csv|tsv|rs|c|h|cpp|hpp|cc|cs|java|kt|go|py|rb|php|js|mjs|cjs|ts|tsx|jsx|css|scss|less|html|htm|vue|svelte|sh|bash|zsh|ps1|psm1|bat|cmd|sql|lua|pl|r|swift|dart|gradle|cmake|make|mk|dockerfile|gitignore|gitattributes|editorconfig|env|srt|vtt|ass|nfo|reg|inf|properties|lock|diff|patch|tex|rst|adoc|asm|s|hlsl|glsl|wgsl|zig|nim|ex|exs|erl|hs|ml|fs|clj|scala|groovy|vb|vbs|tcl|awk|sed|csproj|sln|props|targets|xaml|plist|";
    private static final String IMAGE_EXTENSIONS =
        "|jpg|jpeg|jfif|jpe|png|apng|gif|bmp|dib|ico|cur|webp|avif|heic|heif|hif|tif|tiff|svg|svgz|tga|psd|psb|dds|exr|hdr|jxl|qoi|pbm|pgm|ppm|pnm|wdp|jxr|arw|cr2|cr3|crw|dng|erf|kdc|mef|mos|mrw|nef|nrw|orf|pef|raf|raw|rw2|rwl|sr2|srf|srw|x3f|";
    private static final String VIDEO_EXTENSIONS =
        "|mp4|m4v|mkv|mov|3gp|3g2|webm|avi|mpeg|mpg|mpe|mpv|m2v|ts|mts|m2ts|flv|wmv|asf|ogv|vob|divx|f4v|mxf|rm|rmvb|ivf|";
    private static final String AUDIO_EXTENSIONS =
        "|3ga|aac|ac3|aif|aiff|amr|ape|au|caf|dts|eac3|flac|m4a|m4b|m4p|m4r|mid|midi|mka|mp3|oga|ogg|opus|ra|ram|spx|tta|wav|wave|weba|wma|wv|";

    private final List<BrowserTab> tabs = new ArrayList<>();
    private final Set<String> selectedDocumentIds = new LinkedHashSet<>();
    private final List<ClipboardEntry> clipboard = new ArrayList<>();
    private final List<Entry> visibleEntries = new ArrayList<>();
    private final ExecutorService fileExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService imageExecutor = Executors.newFixedThreadPool(2);
    private final ExecutorService directoryExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService storageMapExecutor = Executors.newSingleThreadExecutor();
    private volatile long directoryLoadGeneration;
    private volatile long storageMapGeneration;
    private AtomicBoolean storageMapCancelled;
    private File storageMapDirectory;
    private int activeTab;
    private boolean storageInitialized;
    private boolean accessPromptShown;
    private TextView location;
    private TextView status;
    private LinearLayout tabStrip;
    private HorizontalScrollView selectionActions;
    private HorizontalScrollView clipboardActions;
    private EditText searchField;
    private FrameLayout entriesContainer;
    private ListView entriesList;
    private GridView entriesGrid;
    private TextView entriesEmpty;
    private EntryAdapter entryAdapter;
    private FrameLayout pageHost;
    private FrameLayout storagePageFrame;
    private LinearLayout browserPage;
    private ImageView appBackgroundImage;
    private View appBackgroundDimOverlay;
    private LinearLayout filterChipContainer;
    private View homePage;
    private LinearLayout bottomNavigation;
    private final List<TextView> navigationItems = new ArrayList<>();
    private final List<LinearLayout> navigationContainers = new ArrayList<>();
    private String currentPage = "home";
    private String categoryFilter = "all";
    private boolean homeCategoryNavigation;
    private boolean suppressSearchTextRefresh;
    private boolean storageAccessKnown;
    private boolean lastStorageAccessGranted;
    private Entry archiveEntry;
    private String archivePrefix = "";
    private LinearLayout archiveContents;
    private AlertDialog archiveProgressDialog;
    private ProgressBar archiveProgressBar;
    private TextView archiveProgressLabel;
    private Button archiveCancelButton;
    private AtomicBoolean archiveCancelled;
    private boolean archiveExtractionInProgress;
    private EditText extractionDestination;
    private String pendingInstallPath;
    private ViewMode viewMode = ViewMode.LIST;
    private SortMode sortMode = SortMode.NAME;
    private boolean clipboardMove;
    private boolean globalSearchActive;
    private boolean searchAllStorage;
    private ImageView searchScopeButton;
    private String pendingSelectedPath;
    private LinearLayout floatingTransferControls;
    private TextView floatingCopy;
    private TextView floatingMove;
    private TextView floatingPaste;

    private enum CollisionChoice {
        KEEP_BOTH,
        REPLACE,
        SKIP
    }

    private interface ArchiveProgress {
        void onProgress(long completed, long total, String name);
    }

    private interface IndexAction {
        void onSelect(int index);
    }

    private static final class ArchiveMember {
        final String path;
        final String name;
        final long size;
        final boolean directory;

        ArchiveMember(String path, String name, long size, boolean directory) {
            this.path = path;
            this.name = name;
            this.size = size;
            this.directory = directory;
        }
    }

    private static final class StorageRingView extends View {
        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();
        private final float progress;

        StorageRingView(Activity activity, float progress) {
            super(activity);
            float density = getResources().getDisplayMetrics().density;
            this.progress = Math.max(0, Math.min(1, progress));
            track.setColor(activity.getColor(R.color.glass_border));
            track.setStyle(Paint.Style.STROKE);
            track.setStrokeWidth(9 * density);
            track.setStrokeCap(Paint.Cap.ROUND);
            fill.setColor(activity.getColor(R.color.category_document));
            fill.setStyle(Paint.Style.STROKE);
            fill.setStrokeWidth(9 * density);
            fill.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float inset = track.getStrokeWidth();
            bounds.set(inset, inset, getWidth() - inset, getHeight() - inset);
            canvas.drawArc(bounds, -90, 360, false, track);
            if (progress > 0) {
                canvas.drawArc(bounds, -90, progress * 360, false, fill);
            }
        }
    }

    private static final class DiskMapFolder {
        final File directory;
        final String name;
        final long size;
        final long itemCount;
        final int inaccessibleDirectories;
        final boolean filesEntry;

        DiskMapFolder(
            File directory, long size, long itemCount, int inaccessibleDirectories
        ) {
            this(directory, size, itemCount, inaccessibleDirectories, false);
        }

        DiskMapFolder(
            File directory, long size, long itemCount, int inaccessibleDirectories,
            boolean filesEntry
        ) {
            this.directory = directory;
            this.name = filesEntry ? "Files in this folder" : directory.getName();
            this.size = size;
            this.itemCount = itemCount;
            this.inaccessibleDirectories = inaccessibleDirectories;
            this.filesEntry = filesEntry;
        }
    }

    private interface DiskMapFolderClick {
        void onClick(DiskMapFolder folder);
    }

    private interface DiskScanProgress {
        void onProgress(int scannedDirectories, long itemCount, long bytes);
    }

    private static final int ICON_ARCHIVE = 1;
    private static final int ICON_FOLDER = 2;
    private static final int ICON_FOLDER_SEARCH = 3;
    private static final int ICON_EXTRACT = 4;
    private static final int ICON_EXTERNAL = 5;
    private static final int ICON_MAP = 6;

    private static final class ActionIconDrawable extends Drawable {
        private final int icon;
        private final int color;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int alpha = 255;
        private android.graphics.ColorFilter colorFilter;

        ActionIconDrawable(int icon, int color) {
            this.icon = icon;
            this.color = color;
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            float scale = Math.min(bounds.width(), bounds.height()) / 24f;
            int save = canvas.save();
            canvas.translate(
                bounds.left + (bounds.width() - 24 * scale) / 2f,
                bounds.top + (bounds.height() - 24 * scale) / 2f
            );
            canvas.scale(scale, scale);
            paint.setColor(color);
            paint.setAlpha(alpha);
            paint.setColorFilter(colorFilter);
            paint.setStyle(Paint.Style.FILL);
            switch (icon) {
                case ICON_ARCHIVE:
                    drawArchive(canvas);
                    break;
                case ICON_FOLDER:
                    drawFolder(canvas);
                    break;
                case ICON_FOLDER_SEARCH:
                    drawFolder(canvas);
                    paint.setColor(Color.rgb(242, 179, 61));
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.2f);
                    canvas.drawCircle(17.2f, 16.8f, 3.4f, paint);
                    canvas.drawLine(19.7f, 19.3f, 22f, 21.6f, paint);
                    break;
                case ICON_EXTRACT:
                    drawExtract(canvas);
                    break;
                case ICON_EXTERNAL:
                    drawExternal(canvas);
                    break;
                case ICON_MAP:
                    drawMap(canvas);
                    break;
                default:
                    drawFolder(canvas);
                    break;
            }
            canvas.restoreToCount(save);
        }

        private void drawArchive(Canvas canvas) {
            android.graphics.Path body = new android.graphics.Path();
            body.moveTo(6, 3);
            body.lineTo(15, 3);
            body.lineTo(19, 7);
            body.lineTo(19, 21);
            body.lineTo(5, 21);
            body.lineTo(5, 4);
            body.close();
            canvas.drawPath(body, paint);

            paint.setColor(Color.argb(150, 0, 0, 0));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.4f);
            canvas.drawLine(11.5f, 7, 11.5f, 20, paint);
            paint.setStyle(Paint.Style.FILL);
            for (float y = 8; y <= 18; y += 3.4f) {
                canvas.drawRect(10.2f, y, 12.8f, y + 1.5f, paint);
            }
        }

        private void drawFolder(Canvas canvas) {
            android.graphics.Path folder = new android.graphics.Path();
            folder.moveTo(2.5f, 6);
            folder.lineTo(9, 6);
            folder.lineTo(11, 8);
            folder.lineTo(20, 8);
            folder.quadTo(21.5f, 8, 21.5f, 9.5f);
            folder.lineTo(21.5f, 18.5f);
            folder.quadTo(21.5f, 20, 20, 20);
            folder.lineTo(4, 20);
            folder.quadTo(2.5f, 20, 2.5f, 18.5f);
            folder.close();
            canvas.drawPath(folder, paint);
        }

        private void drawExtract(Canvas canvas) {
            paint.setStrokeWidth(2.3f);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawLine(4, 17, 4, 20, paint);
            canvas.drawLine(4, 20, 20, 20, paint);
            canvas.drawLine(20, 20, 20, 17, paint);
            canvas.drawLine(12, 3.5f, 12, 14, paint);
            canvas.drawLine(8.5f, 10.5f, 12, 14, paint);
            canvas.drawLine(12, 14, 15.5f, 10.5f, paint);
        }

        private void drawExternal(Canvas canvas) {
            paint.setStrokeWidth(2);
            paint.setStyle(Paint.Style.STROKE);
            android.graphics.Path frame = new android.graphics.Path();
            frame.moveTo(14, 4);
            frame.lineTo(5, 4);
            frame.quadTo(3.5f, 4, 3.5f, 5.5f);
            frame.lineTo(3.5f, 18.5f);
            frame.quadTo(3.5f, 20, 5, 20);
            frame.lineTo(18, 20);
            frame.quadTo(19.5f, 20, 19.5f, 18.5f);
            frame.lineTo(19.5f, 14);
            canvas.drawPath(frame, paint);
            canvas.drawLine(10, 14, 20.5f, 3.5f, paint);
            canvas.drawLine(14.5f, 3.5f, 20.5f, 3.5f, paint);
            canvas.drawLine(20.5f, 3.5f, 20.5f, 9.5f, paint);
        }

        private void drawMap(Canvas canvas) {
            android.graphics.Path map = new android.graphics.Path();
            map.moveTo(2.5f, 5.5f);
            map.lineTo(8.5f, 3.5f);
            map.lineTo(15.5f, 6);
            map.lineTo(21.5f, 3.5f);
            map.lineTo(21.5f, 18.5f);
            map.lineTo(15.5f, 20.5f);
            map.lineTo(8.5f, 18);
            map.lineTo(2.5f, 20.5f);
            map.close();
            canvas.drawPath(map, paint);
            paint.setColor(Color.argb(170, 255, 255, 255));
            paint.setStrokeWidth(1);
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawLine(8.5f, 3.5f, 8.5f, 18, paint);
            canvas.drawLine(15.5f, 6, 15.5f, 20.5f, paint);
        }

        @Override
        public void setAlpha(int value) {
            alpha = value;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter filter) {
            colorFilter = filter;
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }

        @Override
        public int getIntrinsicWidth() {
            return 24;
        }

        @Override
        public int getIntrinsicHeight() {
            return 24;
        }
    }

    private final class DiskTreemapView extends View {
        private final Paint tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sizePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final List<DiskMapFolder> folders = new ArrayList<>();
        private final List<RectF> tileBounds = new ArrayList<>();
        private final DiskMapFolderClick onFolderClick;
        private final int[] colors = {
            Color.rgb(37, 99, 235),
            Color.rgb(249, 115, 22),
            Color.rgb(34, 197, 94),
            Color.rgb(168, 85, 247),
            Color.rgb(239, 68, 68),
            Color.rgb(234, 179, 8)
        };

        DiskTreemapView(DiskMapFolderClick onFolderClick) {
            super(MainActivity.this);
            this.onFolderClick = onFolderClick;
            float scaledDensity = getResources().getDisplayMetrics().scaledDensity;
            namePaint.setColor(Color.WHITE);
            namePaint.setTypeface(android.graphics.Typeface.create(
                "sans-serif-medium", android.graphics.Typeface.NORMAL
            ));
            namePaint.setTextAlign(Paint.Align.CENTER);
            namePaint.setTextSize(13 * scaledDensity);
            sizePaint.setColor(Color.argb(225, 255, 255, 255));
            sizePaint.setTextAlign(Paint.Align.CENTER);
            sizePaint.setTextSize(11 * scaledDensity);
            setContentDescription(
                "Storage usage map. Tap a folder block to view its subfolders."
            );
        }

        void setFolders(List<DiskMapFolder> values) {
            folders.clear();
            folders.addAll(values);
            setVisibility(values.isEmpty() ? View.GONE : View.VISIBLE);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            tileBounds.clear();
            if (folders.isEmpty() || getWidth() <= 0 || getHeight() <= 0) {
                return;
            }
            float x = dp(2);
            float y = dp(2);
            float width = Math.max(0, getWidth() - dp(4));
            float height = Math.max(0, getHeight() - dp(4));
            double remainingSize = 0;
            int count = Math.min(6, folders.size());
            for (int i = 0; i < count; i++) {
                remainingSize += Math.max(1, folders.get(i).size);
            }

            boolean splitVertical = true;
            for (int i = 0; i < count; i++) {
                double weight = Math.max(1, folders.get(i).size);
                boolean last = i == count - 1;
                RectF rect;
                if (splitVertical) {
                    float tileWidth = last || remainingSize <= 0
                        ? width : width * (float) (weight / remainingSize);
                    tileWidth = Math.max(0, Math.min(width, tileWidth));
                    rect = new RectF(x, y, x + tileWidth, y + height);
                    x += tileWidth;
                    width -= tileWidth;
                } else {
                    float tileHeight = last || remainingSize <= 0
                        ? height : height * (float) (weight / remainingSize);
                    tileHeight = Math.max(0, Math.min(height, tileHeight));
                    rect = new RectF(x, y, x + width, y + tileHeight);
                    y += tileHeight;
                    height -= tileHeight;
                }
                remainingSize -= weight;
                splitVertical = !splitVertical;
                float gap = dp(2);
                rect.inset(gap, gap);
                tileBounds.add(rect);
                tilePaint.setColor(colors[i % colors.length]);
                canvas.drawRoundRect(rect, dp(9), dp(9), tilePaint);

                float textWidth = Math.max(0, rect.width() - dp(10));
                String name = fitTreemapLabel(folders.get(i).name, textWidth);
                float centerY = rect.centerY();
                if (rect.width() >= dp(54) && rect.height() >= dp(45)) {
                    canvas.drawText(name, rect.centerX(),
                        centerY - (rect.height() >= dp(60) ? dp(2) : -dp(4)),
                        namePaint);
                    if (rect.height() >= dp(60) && rect.width() >= dp(70)) {
                        canvas.drawText(formatSize(folders.get(i).size),
                            rect.centerX(), centerY + dp(14), sizePaint);
                    }
                }
            }
        }

        private String fitTreemapLabel(String value, float availableWidth) {
            if (namePaint.measureText(value) <= availableWidth) {
                return value;
            }
            String shortened = value;
            while (shortened.length() > 2
                && namePaint.measureText(shortened + "…") > availableWidth) {
                shortened = shortened.substring(0, shortened.length() - 1);
            }
            return shortened.length() < value.length() ? shortened + "…" : shortened;
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {
            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                for (int i = 0; i < tileBounds.size(); i++) {
                    if (tileBounds.get(i).contains(event.getX(), event.getY())) {
                        performClick();
                        onFolderClick.onClick(folders.get(i));
                        return true;
                    }
                }
                return true;
            }
            return event.getAction() == android.view.MotionEvent.ACTION_DOWN;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }
    }

    private final class DiskMapBarView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float progress;

        DiskMapBarView(float progress, int color) {
            super(MainActivity.this);
            this.progress = Math.max(0, Math.min(1, progress));
            trackPaint.setColor(Color.argb(55, 255, 255, 255));
            valuePaint.setColor(color);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float radius = getHeight() / 2f;
            float valueWidth = getWidth() * progress;
            canvas.drawRoundRect(0, 0, getWidth(), getHeight(), radius, radius, trackPaint);
            if (valueWidth > 0) {
                canvas.drawRoundRect(0, 0, valueWidth, getHeight(),
                    radius, radius, valuePaint);
            }
        }
    }

    private final class AudioWaveformView extends View {
        private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint inactivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float progress;

        AudioWaveformView(int accent) {
            super(MainActivity.this);
            activePaint.setColor(accent);
            activePaint.setStrokeCap(Paint.Cap.ROUND);
            inactivePaint.setColor(Color.argb(110, 255, 255, 255));
            inactivePaint.setStrokeCap(Paint.Cap.ROUND);
        }

        void setProgress(float value) {
            progress = Math.max(0f, Math.min(1f, value));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int bars = 35;
            float centerY = getHeight() * 0.5f;
            float spacing = getWidth() / (bars + 1f);
            float stroke = Math.max(dp(2), spacing * 0.42f);
            activePaint.setStrokeWidth(stroke);
            inactivePaint.setStrokeWidth(stroke);
            for (int i = 0; i < bars; i++) {
                float phase = (float) Math.sin((i + 2) * 0.73)
                    * (float) Math.sin((i + 4) * 0.21);
                float height = dp(8) + Math.abs(phase) * getHeight() * 0.42f;
                float x = spacing * (i + 1);
                Paint paint = (float) i / bars <= progress ? activePaint : inactivePaint;
                canvas.drawLine(x, centerY - height * 0.5f,
                    x, centerY + height * 0.5f, paint);
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        lastStorageAccessGranted = hasStorageAccess();
        storageAccessKnown = true;
        buildScreen();
        applyHyperGlass();
        applySavedAppBackground();
        updateStorageAccess();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (location != null) {
            if (pendingInstallPath != null
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && getPackageManager().canRequestPackageInstalls()) {
                String path = pendingInstallPath;
                pendingInstallPath = null;
                installApk(new File(path));
            }
            boolean storageAccessGranted = hasStorageAccess();
            if (!storageAccessKnown
                || storageAccessGranted != lastStorageAccessGranted) {
                updateStorageAccess();
            } else if ("storage".equals(currentPage)) {
                refresh();
            }
        }
    }

    private void buildScreen() {
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setFitsSystemWindows(true);
        shell.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        pageHost = new FrameLayout(this);
        browserPage = buildBrowserPage();
        storagePageFrame = new FrameLayout(this);
        storagePageFrame.addView(browserPage, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        floatingTransferControls = buildFloatingTransferControls();
        FrameLayout.LayoutParams transferParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(54), Gravity.BOTTOM | Gravity.END
        );
        transferParams.setMargins(0, 0, dp(18), dp(14));
        storagePageFrame.addView(floatingTransferControls, transferParams);
        shell.addView(pageHost, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));
        bottomNavigation = buildBottomNavigation();
        LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(60)
        );
        navParams.setMargins(dp(28), 0, dp(28), dp(8));
        shell.addView(bottomNavigation, navParams);
        FrameLayout root = new FrameLayout(this);
        appBackgroundImage = new ImageView(this);
        appBackgroundImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        appBackgroundImage.setVisibility(View.GONE);
        root.addView(appBackgroundImage, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        appBackgroundDimOverlay = new View(this);
        appBackgroundDimOverlay.setBackgroundColor(Color.argb(48, 0, 0, 0));
        appBackgroundDimOverlay.setVisibility(View.GONE);
        root.addView(appBackgroundDimOverlay, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        root.addView(shell, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        setContentView(root);
        showPage("home");
    }

    private LinearLayout buildBrowserPage() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(10), dp(16), dp(10));
        root.setBackgroundColor(android.graphics.Color.TRANSPARENT);

        LinearLayout titleRow = createPageHeader("Explore Files");
        ((TextView) titleRow.getChildAt(0)).setTextColor(Color.WHITE);
        addStorageHeaderIcon(titleRow, android.R.drawable.ic_menu_manage,
            "Settings", view -> showPage("settings"));
        addStorageHeaderIcon(titleRow, R.drawable.action_menu,
            "Storage actions", this::showStorageActionsPopup);
        root.addView(titleRow);

        LinearLayout locationRow = new LinearLayout(this);
        locationRow.setGravity(Gravity.CENTER_VERTICAL);
        location = new TextView(this);
        location.setTextSize(12);
        location.setTextColor(Color.argb(215, 255, 255, 255));
        location.setSingleLine(true);
        location.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        location.setPadding(dp(6), 0, dp(6), 0);
        locationRow.addView(location, new LinearLayout.LayoutParams(
            0, dp(38), 1
        ));
        root.addView(locationRow);

        HorizontalScrollView tabsScroll = new HorizontalScrollView(this);
        tabsScroll.setHorizontalScrollBarEnabled(false);
        tabsScroll.setFillViewport(true);
        tabStrip = new LinearLayout(this);
        tabStrip.setOrientation(LinearLayout.HORIZONTAL);
        tabStrip.setGravity(Gravity.CENTER_VERTICAL);
        tabStrip.setPadding(dp(4), dp(3), dp(4), dp(3));
        tabStrip.setBackground(storageGlassBackground(22));
        tabsScroll.addView(tabStrip);
        LinearLayout.LayoutParams tabsParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(50)
        );
        tabsParams.setMargins(0, dp(2), 0, dp(4));
        root.addView(tabsScroll, tabsParams);

        searchField = new EditText(this);
        searchField.setSingleLine(true);
        searchField.setTextSize(18);
        searchField.setHint("Search files and folders...");
        searchField.setInputType(InputType.TYPE_CLASS_TEXT);
        searchField.setTextColor(Color.WHITE);
        searchField.setHintTextColor(Color.argb(190, 255, 255, 255));
        searchField.setPadding(dp(8), 0, dp(8), 0);
        searchField.setBackgroundColor(Color.TRANSPARENT);
        android.graphics.drawable.Drawable searchIcon =
            getDrawable(android.R.drawable.ic_menu_search).mutate();
        searchIcon.setColorFilter(Color.WHITE,
            android.graphics.PorterDuff.Mode.SRC_IN);
        searchIcon.setBounds(0, 0, dp(18), dp(18));
        searchField.setCompoundDrawablesRelative(searchIcon, null, null, null);
        searchField.setCompoundDrawablePadding(dp(10));
        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence value, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence value, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable value) {
                if (!suppressSearchTextRefresh && "storage".equals(currentPage)) {
                    refresh();
                }
            }
        });
        LinearLayout searchBar = new LinearLayout(this);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);
        searchBar.setPadding(dp(10), 0, dp(6), 0);
        searchBar.setBackground(storageGlassBackground(28));
        searchBar.setClipToOutline(true);
        searchBar.addView(searchField, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1
        ));
        addStorageSearchIcon(searchBar, android.R.drawable.ic_btn_speak_now,
            "Voice search", this::startVoiceSearch);
        searchScopeButton = addStorageSearchIcon(searchBar,
            android.R.drawable.ic_menu_manage, "Search all shared storage",
            this::toggleSearchScope);
        searchScopeButton.setImageBitmap(createSearchScopeIcon());
        updateSearchScopeIcon();
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(52)
        );
        searchParams.setMargins(0, dp(8), 0, dp(8));
        root.addView(searchBar, searchParams);

        HorizontalScrollView filtersScroll = new HorizontalScrollView(this);
        filtersScroll.setHorizontalScrollBarEnabled(false);
        filtersScroll.setBackground(storageGlassBackground(22));
        filtersScroll.setClipToOutline(true);
        filterChipContainer = new LinearLayout(this);
        filterChipContainer.setOrientation(LinearLayout.HORIZONTAL);
        filterChipContainer.setGravity(Gravity.CENTER_VERTICAL);
        filterChipContainer.setPadding(dp(4), 0, dp(4), 0);
        renderFilterChips();
        filtersScroll.addView(filterChipContainer);
        LinearLayout.LayoutParams filtersParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(36)
        );
        filtersParams.setMargins(0, dp(2), 0, dp(8));
        root.addView(filtersScroll, filtersParams);

        LinearLayout selectionActionItems = new LinearLayout(this);
        selectionActionItems.setOrientation(LinearLayout.HORIZONTAL);
        addAction(selectionActionItems, "Copy", () -> copySelection(false));
        addAction(selectionActionItems, "Move", () -> copySelection(true));
        addAction(selectionActionItems, "Delete", this::deleteSelection);
        addAction(selectionActionItems, "Clear", this::clearSelection);
        addAction(selectionActionItems, "Compress ZIP", this::compressSelection);
        selectionActions = actionScroll(selectionActionItems);
        root.addView(selectionActions, actionScrollParams());

        LinearLayout clipboardActionItems = new LinearLayout(this);
        clipboardActionItems.setOrientation(LinearLayout.HORIZONTAL);
        addAction(clipboardActionItems, "Paste", this::pasteClipboard);
        addAction(clipboardActionItems, "Clear clipboard", this::clearClipboard);
        clipboardActions = actionScroll(clipboardActionItems);
        root.addView(clipboardActions, actionScrollParams());

        status = new TextView(this);
        status.setTextSize(13);
        status.setTextColor(Color.argb(205, 255, 255, 255));
        status.setPadding(dp(2), dp(4), dp(2), dp(4));
        root.addView(status);

        entriesContainer = new FrameLayout(this);
        entriesContainer.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        entriesContainer.setClipToOutline(true);
        entriesList = new ListView(this);
        entriesList.setBackgroundColor(Color.TRANSPARENT);
        entriesList.setCacheColorHint(Color.TRANSPARENT);
        entriesList.setDivider(new InsetDrawable(
            new android.graphics.drawable.ColorDrawable(getColor(R.color.glass_border)),
            dp(52), 0, dp(8), 0
        ));
        entriesList.setDividerHeight(dp(1));
        entriesList.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        entriesList.setPadding(dp(8), dp(4), dp(8), dp(64));
        entriesList.setClipToPadding(false);

        entriesGrid = new GridView(this);
        entriesGrid.setNumColumns(2);
        entriesGrid.setHorizontalSpacing(dp(6));
        entriesGrid.setVerticalSpacing(dp(6));
        entriesGrid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        entriesGrid.setBackgroundColor(Color.TRANSPARENT);
        entriesGrid.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        entriesGrid.setPadding(dp(8), dp(4), dp(8), dp(64));
        entriesGrid.setClipToPadding(false);
        entriesGrid.setVisibility(View.GONE);

        entryAdapter = new EntryAdapter();
        entriesList.setAdapter(entryAdapter);
        entriesGrid.setAdapter(entryAdapter);
        entriesEmpty = makeText("", 13, R.color.secondary_text);
        entriesEmpty.setGravity(Gravity.TOP | Gravity.START);
        entriesEmpty.setPadding(dp(14), dp(18), dp(14), dp(18));
        entriesEmpty.setVisibility(View.GONE);
        entriesContainer.addView(entriesList, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        entriesContainer.addView(entriesGrid, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        entriesContainer.addView(entriesEmpty, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.START
        ));
        root.addView(entriesContainer, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));

        return root;
    }

    private GradientDrawable storageGlassBackground(int radiusDp) {
        GradientDrawable background = roundedFill(
            Color.argb(76, 20, 22, 28), dp(radiusDp)
        );
        background.setStroke(dp(1), Color.argb(115, 255, 255, 255));
        return background;
    }

    private GradientDrawable storageTabBackground(boolean selected) {
        GradientDrawable background = roundedFill(
            selected ? Color.argb(76, 255, 255, 255) : Color.TRANSPARENT,
            dp(18)
        );
        background.setStroke(dp(1), selected
            ? Color.argb(105, 255, 255, 255) : Color.TRANSPARENT);
        return background;
    }

    private void addStorageHeaderIcon(
        LinearLayout parent, int resource, String description,
        java.util.function.Consumer<View> action
    ) {
        ImageView icon = new ImageView(this);
        icon.setImageResource(resource);
        icon.setColorFilter(Color.WHITE);
        icon.setContentDescription(description);
        icon.setPadding(dp(9), dp(9), dp(9), dp(9));
        icon.setBackground(storageGlassBackground(22));
        icon.setOnClickListener(action::accept);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(40), dp(40));
        params.setMargins(dp(4), 0, 0, 0);
        parent.addView(icon, params);
    }

    private ImageView addStorageSearchIcon(
        LinearLayout parent, int resource, String description, Runnable action
    ) {
        ImageView icon = new ImageView(this);
        icon.setImageResource(resource);
        icon.setColorFilter(Color.WHITE);
        icon.setContentDescription(description);
        icon.setPadding(dp(10), dp(10), dp(10), dp(10));
        icon.setOnClickListener(view -> action.run());
        parent.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(48)));
        return icon;
    }

    private Bitmap createSearchScopeIcon() {
        float density = getResources().getDisplayMetrics().density;
        int size = dp(21);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        float iconScale = size / (24f * density);
        canvas.scale(iconScale, iconScale);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(1.8f * density);

        float left = 2.5f * density;
        float right = 21.5f * density;
        float radius = 2.3f * density;
        float[] rows = { 5f * density, 12f * density, 19f * density };
        float[] knobs = { 9f * density, 16f * density, 11f * density };
        for (int i = 0; i < rows.length; i++) {
            canvas.drawLine(left, rows[i], knobs[i] - radius - density, rows[i], paint);
            canvas.drawLine(knobs[i] + radius + density, rows[i], right, rows[i], paint);
            canvas.drawCircle(knobs[i], rows[i], radius, paint);
        }
        return bitmap;
    }

    private void toggleSearchScope() {
        searchAllStorage = !searchAllStorage;
        globalSearchActive = searchAllStorage;
        updateSearchScopeIcon();
        if (!searchField.getText().toString().trim().isEmpty()) {
            refresh();
        }
    }

    private void updateSearchScopeIcon() {
        if (searchScopeButton == null) {
            return;
        }
        searchScopeButton.setContentDescription(searchAllStorage
            ? "Search this folder" : "Search all shared storage");
        searchScopeButton.setBackground(searchAllStorage
            ? roundedFill(Color.argb(55, 255, 255, 255), dp(14))
            : new ColorDrawable(Color.TRANSPARENT));
        searchField.setHint(searchAllStorage
            ? "Search all shared storage..." : "Search files and folders...");
    }

    private void startVoiceSearch() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Search files and folders");
        try {
            startActivityForResult(intent, REQUEST_VOICE_SEARCH);
        } catch (ActivityNotFoundException exception) {
            showError("Voice search is unavailable", exception);
        }
    }

    private LinearLayout createPageHeader(String title) {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = makeText(title, 23, R.color.primary_text);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(heading, new LinearLayout.LayoutParams(
            0, dp(48), 1
        ));
        return header;
    }

    private View buildHomePage() {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(10), dp(16), dp(4));

        LinearLayout header = createPageHeader("Files & Storage");
        addHeaderIcon(header, android.R.drawable.ic_menu_preferences,
            "Settings", () -> showPage("settings"));
        addHeaderIcon(header, android.R.drawable.ic_popup_sync,
            "Refresh", () -> {
                if (hasStorageAccess()) {
                    refresh();
                }
                showPage("home");
            });
        content.addView(header);

        LinearLayout storageCard = createCard();
        storageCard.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        TextView storageTitle = makeText("Storage Overview", 16, R.color.primary_text);
        storageTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        storageCard.addView(storageTitle);
        File storageRoot = Environment.getExternalStorageDirectory();
        long totalBytes = storageRoot.getTotalSpace();
        long freeBytes = storageRoot.getUsableSpace();
        long usedBytes = Math.max(0, totalBytes - freeBytes);
        LinearLayout usageRow = new LinearLayout(this);
        usageRow.setGravity(Gravity.CENTER_VERTICAL);
        usageRow.setPadding(0, dp(10), 0, dp(2));
        float percent = totalBytes <= 0 ? 0 : (float) usedBytes / totalBytes;
        usageRow.addView(new StorageRingView(this, percent),
            new LinearLayout.LayoutParams(dp(82), dp(82)));
        LinearLayout volumeDetails = new LinearLayout(this);
        volumeDetails.setOrientation(LinearLayout.VERTICAL);
        volumeDetails.setPadding(dp(12), 0, 0, 0);
        addVolumeDetails(volumeDetails, storageRoot, "Internal Storage");
        for (File removable : removableStorageRoots(storageRoot)) {
            addVolumeDetails(volumeDetails, removable, removable.getName());
        }
        usageRow.addView(volumeDetails, new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        storageCard.addView(usageRow);
        if (hasStorageAccess()) {
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            View browseStorage = createStorageOverviewAction(
                "Browse storage", ICON_FOLDER, R.color.category_document, false,
                () -> showPage("storage")
            );
            View diskMap = createStorageOverviewAction(
                "Disk Map", ICON_MAP, R.color.category_document, true, () -> {
                    if (hasStorageAccess()) {
                        storageMapDirectory = null;
                        showPage("disk-map");
                    } else {
                        requestStorageAccess();
                    }
                }
            );
            LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
                0, dp(40), 1
            );
            actionParams.setMargins(0, dp(12), dp(8), 0);
            actions.addView(browseStorage, actionParams);
            LinearLayout.LayoutParams mapParams = new LinearLayout.LayoutParams(
                0, dp(40), 1
            );
            mapParams.setMargins(dp(2), dp(12), 0, 0);
            actions.addView(diskMap, mapParams);
            storageCard.addView(actions);
            TextView storageHint = makeText(
                "View full space distribution and largest folders",
                11, R.color.secondary_text
            );
            storageHint.setGravity(Gravity.CENTER);
            storageHint.setPadding(0, dp(6), 0, 0);
            storageCard.addView(storageHint);
        } else {
            Button grant = new Button(this);
            grant.setText("Grant storage access");
            styleButton(grant);
            grant.setOnClickListener(view -> requestStorageAccess());
            storageCard.addView(grant);
        }
        content.addView(storageCard);

        addSectionHeading(content, "Categories", "See all", () -> showPage("storage"));
        LinearLayout categoryCard = createCard();
        categoryCard.setPadding(dp(6), dp(6), dp(6), dp(6));
        categoryCard.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        LinearLayout firstCategoryRow = new LinearLayout(this);
        addCategoryTile(firstCategoryRow, "Downloads",
            R.drawable.icon_downloads, "downloads");
        addCategoryTile(firstCategoryRow, "Documents",
            R.drawable.icon_document, "documents");
        addCategoryTile(firstCategoryRow, "Images",
            R.drawable.icon_images, "images");
        categoryCard.addView(firstCategoryRow);
        LinearLayout secondCategoryRow = new LinearLayout(this);
        addCategoryTile(secondCategoryRow, "Audio",
            R.drawable.icon_audio, "audio");
        addCategoryTile(secondCategoryRow, "Videos",
            R.drawable.icon_video, "videos");
        addCategoryTile(secondCategoryRow, "Archives",
            R.drawable.icon_archive_zip, "archives");
        categoryCard.addView(secondCategoryRow);
        content.addView(categoryCard);

        addSectionHeading(content, "Recent Files", "See all", () -> showPage("recent"));
        addRecentFileRows(content, 30);
        return content;
    }

    private View createStorageOverviewAction(
        String label, int icon, int iconColor, boolean arrow, Runnable action
    ) {
        LinearLayout button = new LinearLayout(this);
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setPadding(dp(12), 0, dp(10), 0);
        button.setBackground(new RippleDrawable(
            ColorStateList.valueOf(getColor(R.color.rusty_orange_light)),
            roundedBackground(getColor(R.color.card_background), dp(22)),
            null
        ));
        ImageView iconView = new ImageView(this);
        iconView.setImageDrawable(new ActionIconDrawable(icon, getColor(iconColor)));
        button.addView(iconView, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView title = makeText(label, 12, R.color.primary_text);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setSingleLine(true);
        button.addView(title, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1
        ));
        if (arrow) {
            TextView trailing = makeText("→", 20, R.color.primary_text);
            trailing.setGravity(Gravity.CENTER);
            button.addView(trailing, new LinearLayout.LayoutParams(dp(24),
                ViewGroup.LayoutParams.MATCH_PARENT));
        }
        button.setContentDescription(label);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private View buildStorageMapPage() {
        if (storageMapCancelled != null) {
            storageMapCancelled.set(true);
        }
        long generation = ++storageMapGeneration;
        AtomicBoolean cancelled = new AtomicBoolean();
        storageMapCancelled = cancelled;
        File storageRoot = Environment.getExternalStorageDirectory();
        File currentDirectory = storageMapDirectory == null
            ? storageRoot : storageMapDirectory;
        boolean atRoot = currentDirectory.equals(storageRoot);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(10), dp(16), dp(8));
        LinearLayout header = createPageHeader("Disk Map");
        addHeaderIcon(header, android.R.drawable.ic_menu_close_clear_cancel,
            "Close Disk Map", () -> showPage("home"));
        if (!atRoot) {
            addHeaderIcon(header, android.R.drawable.arrow_up_float,
                "Go to parent folder", this::goToStorageMapParent);
        }
        addHeaderIcon(header, android.R.drawable.ic_popup_sync,
            "Rescan storage", () -> showPage("disk-map"));
        page.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(4), dp(6), dp(4), dp(48));

        LinearLayout mapCard = createCard();
        mapCard.setPadding(dp(16), dp(14), dp(16), dp(12));
        mapCard.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        TextView mapHeading = makeText("Storage Usage Map", 17, R.color.primary_text);
        mapHeading.setTypeface(null, android.graphics.Typeface.BOLD);
        mapCard.addView(mapHeading);
        TextView currentPath = makeText(
            getStorageMapDisplayPath(storageRoot, currentDirectory),
            11, R.color.secondary_text
        );
        currentPath.setSingleLine(true);
        currentPath.setEllipsize(android.text.TextUtils.TruncateAt.START);
        LinearLayout.LayoutParams pathParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        pathParams.topMargin = dp(4);
        mapCard.addView(currentPath, pathParams);
        TextView summaryLabel = makeText("Calculating folder contents...", 12,
            R.color.secondary_text);
        mapCard.addView(summaryLabel);
        TextView openInStorage = makeText("Open this folder in Storage", 11,
            R.color.primary_text);
        openInStorage.setGravity(Gravity.CENTER);
        openInStorage.setPadding(dp(12), dp(7), dp(12), dp(7));
        openInStorage.setBackground(roundedFill(
            getColor(R.color.glass_surface), dp(16)
        ));
        openInStorage.setContentDescription("Open current folder in Storage");
        openInStorage.setOnClickListener(
            view -> browseStorageMapDirectory(currentDirectory)
        );
        LinearLayout.LayoutParams openParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        openParams.topMargin = dp(6);
        mapCard.addView(openInStorage, openParams);

        FrameLayout mapFrame = new FrameLayout(this);
        LinearLayout.LayoutParams mapFrameParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(190)
        );
        mapFrameParams.topMargin = dp(8);
        mapCard.addView(mapFrame, mapFrameParams);
        DiskTreemapView treemap = new DiskTreemapView(this::activateStorageMapEntry);
        treemap.setVisibility(View.GONE);
        mapFrame.addView(treemap, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        LinearLayout loading = new LinearLayout(this);
        loading.setGravity(Gravity.CENTER);
        ProgressBar spinner = new ProgressBar(this);
        spinner.setIndeterminate(true);
        loading.addView(spinner, new LinearLayout.LayoutParams(dp(26), dp(26)));
        TextView loadingLabel = makeText("Scanning shared storage...", 13,
            R.color.secondary_text);
        LinearLayout.LayoutParams loadingLabelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        loadingLabelParams.setMargins(dp(10), 0, 0, 0);
        loading.addView(loadingLabel, loadingLabelParams);
        mapFrame.addView(loading, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        TextView mapHint = makeText(
            "Tap a folder block to drill down. Files here opens in Storage.",
            11, R.color.secondary_text
        );
        mapHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams mapHintParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(30)
        );
        mapHintParams.topMargin = dp(4);
        mapCard.addView(mapHint, mapHintParams);
        TextView accessNote = makeText("", 11, R.color.secondary_text);
        accessNote.setPadding(0, dp(3), 0, 0);
        accessNote.setVisibility(View.GONE);
        mapCard.addView(accessNote);
        content.addView(mapCard);

        LinearLayout largestCard = createCard();
        largestCard.setPadding(dp(16), dp(14), dp(16), dp(12));
        largestCard.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        TextView largestHeading = makeText(
            "Folders and files in this folder", 17, R.color.primary_text
        );
        largestHeading.setTypeface(null, android.graphics.Typeface.BOLD);
        largestCard.addView(largestHeading);
        LinearLayout largestFolders = new LinearLayout(this);
        largestFolders.setOrientation(LinearLayout.VERTICAL);
        largestFolders.setPadding(0, dp(6), 0, 0);
        largestFolders.addView(makeText(
            "Folder sizes will appear when the scan finishes.", 12,
            R.color.secondary_text
        ));
        largestCard.addView(largestFolders);
        content.addView(largestCard);

        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));

        if (!hasStorageAccess()) {
            spinner.setVisibility(View.GONE);
            loadingLabel.setText("Storage access is needed to scan folders.");
            Button grant = new Button(this);
            grant.setText("Grant storage access");
            styleButton(grant);
            grant.setOnClickListener(view -> requestStorageAccess());
            mapCard.addView(grant);
            largestFolders.removeAllViews();
            largestFolders.addView(makeText(
                "Grant access, then reopen Disk Map.", 12, R.color.secondary_text
            ));
        } else {
            scanStorageMap(
                generation, cancelled, currentDirectory, summaryLabel,
                loadingLabel, loading, spinner, treemap, largestFolders, accessNote
            );
        }
        return page;
    }

    private void scanStorageMap(
        long generation,
        AtomicBoolean cancelled,
        File currentDirectory,
        TextView summaryLabel,
        TextView loadingLabel,
        View loading,
        ProgressBar spinner,
        DiskTreemapView treemap,
        LinearLayout largestFolders,
        TextView accessNote
    ) {
        storageMapExecutor.execute(() -> {
            File[] rootChildren;
            try {
                rootChildren = currentDirectory.listFiles();
            } catch (SecurityException exception) {
                rootChildren = null;
            }
            if (rootChildren == null) {
                runOnUiThread(() -> {
                    if (currentPage.equals("disk-map")
                        && generation == storageMapGeneration) {
                        spinner.setVisibility(View.GONE);
                        loadingLabel.setText("Could not read this folder.");
                        largestFolders.removeAllViews();
                        largestFolders.addView(makeText(
                            "Folder scan failed: " + currentDirectory.getAbsolutePath(),
                            12, R.color.secondary_text
                        ));
                    }
                });
                return;
            }

            List<File> directories = new ArrayList<>();
            int inaccessible = 0;
            long directFileBytes = 0;
            long directFileCount = 0;
            for (File child : rootChildren) {
                if (cancelled.get()) {
                    return;
                }
                try {
                    if (child.isDirectory()) {
                        if (child.canRead()) {
                            directories.add(child);
                        } else {
                            inaccessible++;
                        }
                    } else if (child.isFile()) {
                        directFileCount = saturatedAdd(directFileCount, 1);
                        directFileBytes = saturatedAdd(directFileBytes, child.length());
                    }
                } catch (SecurityException exception) {
                    inaccessible++;
                }
            }

            List<DiskMapFolder> results = new ArrayList<>();
            for (int i = 0; i < directories.size() && !cancelled.get(); i++) {
                File directory = directories.get(i);
                int completedFolders = i + 1;
                int totalFolders = directories.size();
                String folderName = directory.getName();
                long[] lastUiUpdate = { 0 };
                DiskMapFolder result = scanDiskMapFolder(
                    directory, cancelled, (scannedDirectories, itemCount, bytes) -> {
                        long now = android.os.SystemClock.elapsedRealtime();
                        if (now - lastUiUpdate[0] < 400) {
                            return;
                        }
                        lastUiUpdate[0] = now;
                        runOnUiThread(() -> {
                            if (currentPage.equals("disk-map")
                                && generation == storageMapGeneration
                                && !cancelled.get()) {
                                loadingLabel.setText("Scanning " + folderName + " · "
                                    + completedFolders + "/" + totalFolders + " folders · "
                                    + scannedDirectories + " directories · "
                                    + formatSize(bytes));
                            }
                        });
                    }
                );
                results.add(result);
                inaccessible += result.inaccessibleDirectories;
                runOnUiThread(() -> {
                    if (currentPage.equals("disk-map")
                        && generation == storageMapGeneration
                        && !cancelled.get()) {
                        loadingLabel.setText("Scanned " + completedFolders + "/"
                            + totalFolders + " folders · " + folderName);
                    }
                });
            }
            if (cancelled.get()) {
                return;
            }
            if (directFileCount > 0) {
                results.add(new DiskMapFolder(
                    currentDirectory, directFileBytes, directFileCount, 0, true
                ));
            }
            results.sort((left, right) -> Long.compare(right.size, left.size));
            int skippedFolders = inaccessible;
            long totalBytes = 0;
            long totalItems = 0;
            for (DiskMapFolder result : results) {
                totalBytes = saturatedAdd(totalBytes, result.size);
                if (!result.filesEntry) {
                    totalItems = saturatedAdd(totalItems, result.itemCount);
                }
            }
            totalItems = saturatedAdd(totalItems, directories.size());
            totalItems = saturatedAdd(totalItems, directFileCount);
            long scannedBytes = totalBytes;
            long scannedItems = totalItems;
            runOnUiThread(() -> {
                if (!currentPage.equals("disk-map")
                    || generation != storageMapGeneration
                    || cancelled.get()) {
                    return;
                }
                loading.setVisibility(View.GONE);
                summaryLabel.setText(formatSize(scannedBytes) + " total · "
                    + scannedItems + " items in this folder");
                if (results.isEmpty()) {
                    accessNote.setVisibility(View.VISIBLE);
                    accessNote.setText(skippedFolders > 0
                        ? "No readable folders or files were found."
                        : "This folder is empty.");
                    largestFolders.removeAllViews();
                    largestFolders.addView(makeText(
                        "There are no subfolders or files to display.", 12,
                        R.color.secondary_text
                    ));
                    return;
                }
                treemap.setFolders(results);
                largestFolders.removeAllViews();
                long largestSize = Math.max(1, results.get(0).size);
                for (int i = 0; i < results.size(); i++) {
                    DiskMapFolder folder = results.get(i);
                    addDiskMapFolderRow(largestFolders, folder, largestSize, i);
                    if (i < results.size() - 1) {
                        addPanelDivider(largestFolders);
                    }
                }
                if (skippedFolders > 0) {
                    accessNote.setVisibility(View.VISIBLE);
                    accessNote.setText(skippedFolders
                        + " folder" + (skippedFolders == 1 ? "" : "s")
                        + " could not be read; Android may restrict protected folders.");
                }
            });
        });
    }

    private long saturatedAdd(long left, long right) {
        return Long.MAX_VALUE - left < right ? Long.MAX_VALUE : left + right;
    }

    private String getStorageMapDisplayPath(File root, File directory) {
        if (directory.equals(root)) {
            return "Internal storage";
        }
        String rootPath = root.getAbsolutePath();
        String directoryPath = directory.getAbsolutePath();
        String relativePath = directoryPath.startsWith(rootPath + File.separator)
            ? directoryPath.substring(rootPath.length() + 1) : directoryPath;
        return "Internal storage / " + relativePath.replace(
            File.separator, " / "
        );
    }

    private DiskMapFolder scanDiskMapFolder(
        File root,
        AtomicBoolean cancelled,
        DiskScanProgress progress
    ) {
        ArrayDeque<File> pending = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        pending.add(root);
        long bytes = 0;
        long itemCount = 0;
        int scannedDirectories = 0;
        int inaccessible = 0;
        long lastUpdate = 0;
        while (!pending.isEmpty() && !cancelled.get()) {
            File directory = pending.removeLast();
            String canonical;
            try {
                canonical = directory.getCanonicalPath();
            } catch (IOException | SecurityException exception) {
                inaccessible++;
                continue;
            }
            if (!visited.add(canonical)) {
                continue;
            }
            File[] children;
            try {
                children = directory.listFiles();
            } catch (SecurityException exception) {
                children = null;
            }
            if (children == null) {
                inaccessible++;
                continue;
            }
            scannedDirectories++;
            for (File child : children) {
                if (cancelled.get()) {
                    break;
                }
                if (itemCount < Long.MAX_VALUE) {
                    itemCount++;
                }
                try {
                    if (child.isDirectory()) {
                        pending.addLast(child);
                    } else if (child.isFile()) {
                        long length = child.length();
                        bytes = Long.MAX_VALUE - bytes < length
                            ? Long.MAX_VALUE : bytes + length;
                    }
                } catch (SecurityException exception) {
                    inaccessible++;
                }
            }
            long now = android.os.SystemClock.elapsedRealtime();
            if (now - lastUpdate >= 400) {
                lastUpdate = now;
                progress.onProgress(scannedDirectories, itemCount, bytes);
            }
        }
        return new DiskMapFolder(root, bytes, itemCount, inaccessible);
    }

    private void addDiskMapFolderRow(
        LinearLayout parent, DiskMapFolder folder, long largestSize, int index
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(8), dp(2), dp(8));
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(new ActionIconDrawable(
            ICON_FOLDER, diskMapColor(index)
        ));
        row.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(34)));

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(10), 0, dp(8), 0);
        TextView name = makeText(folder.name, 14, R.color.primary_text);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        details.addView(name);
        String itemSummary = folder.filesEntry
            ? folder.itemCount + " files here"
            : folder.itemCount + " items inside";
        details.addView(makeText(
            formatSize(folder.size) + " · " + itemSummary,
            11, R.color.secondary_text
        ));
        row.addView(details, new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        float fraction = largestSize <= 0 ? 0
            : (float) folder.size / (float) largestSize;
        DiskMapBarView bar = new DiskMapBarView(fraction, diskMapColor(index));
        row.addView(bar, new LinearLayout.LayoutParams(dp(92), dp(8)));
        row.setContentDescription(folder.name + ", " + formatSize(folder.size)
            + ", " + itemSummary);
        row.setBackground(new android.graphics.drawable.RippleDrawable(
            ColorStateList.valueOf(getColor(R.color.rusty_orange_light)),
            new ColorDrawable(Color.TRANSPARENT),
            roundedBackground(Color.WHITE, dp(12))
        ));
        row.setOnClickListener(view -> activateStorageMapEntry(folder));
        parent.addView(row, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(58)
        ));
    }

    private int diskMapColor(int index) {
        int[] colors = {
            Color.rgb(37, 99, 235),
            Color.rgb(249, 115, 22),
            Color.rgb(34, 197, 94),
            Color.rgb(168, 85, 247),
            Color.rgb(239, 68, 68),
            Color.rgb(234, 179, 8)
        };
        return colors[index % colors.length];
    }

    private void activateStorageMapEntry(DiskMapFolder folder) {
        if (folder.filesEntry) {
            browseStorageMapDirectory(folder.directory);
            return;
        }
        File storageRoot = Environment.getExternalStorageDirectory();
        try {
            String rootPath = storageRoot.getCanonicalPath();
            String folderPath = folder.directory.getCanonicalPath();
            if (!folderPath.equals(rootPath)
                && !folderPath.startsWith(rootPath + File.separator)) {
                showError("Could not open this folder",
                    new IOException("Folder is outside shared storage: " + folderPath));
                return;
            }
            if (!folder.directory.isDirectory() || !folder.directory.canRead()) {
                showError("Could not open this folder",
                    new IOException(folder.directory.getAbsolutePath()));
                return;
            }
        } catch (IOException | SecurityException exception) {
            showError("Could not open this folder", new IOException(
                folder.directory.getAbsolutePath(), exception
            ));
            return;
        }
        storageMapDirectory = folder.directory;
        showPage("disk-map");
    }

    private void goToStorageMapParent() {
        File storageRoot = Environment.getExternalStorageDirectory();
        File currentDirectory = storageMapDirectory == null
            ? storageRoot : storageMapDirectory;
        if (currentDirectory.equals(storageRoot)) {
            return;
        }
        File parent = currentDirectory.getParentFile();
        String rootPath = storageRoot.getAbsolutePath();
        String parentPath = parent == null ? "" : parent.getAbsolutePath();
        storageMapDirectory = parent == null
            || (!parentPath.equals(rootPath)
                && !parentPath.startsWith(rootPath + File.separator))
            ? null : parent;
        showPage("disk-map");
    }

    private boolean isAtStorageMapRoot() {
        File currentDirectory = storageMapDirectory;
        return currentDirectory == null
            || currentDirectory.equals(Environment.getExternalStorageDirectory());
    }

    private void browseStorageMapDirectory(File directory) {
        try {
            if (!directory.isDirectory() || !directory.canRead()) {
                showError("Could not open this folder",
                    new IOException(directory.getAbsolutePath()));
                return;
            }
        } catch (SecurityException exception) {
            showError("Could not open this folder", exception);
            return;
        }
        if (tabs.isEmpty()) {
            tabs.add(new BrowserTab(new Folder(
                Environment.getExternalStorageDirectory().getAbsolutePath(),
                "Internal storage"
            )));
            activeTab = 0;
        }
        tabs.set(activeTab, new BrowserTab(new Folder(
            directory.getAbsolutePath(),
            directory.equals(Environment.getExternalStorageDirectory())
                ? "Internal storage" : directory.getName()
        )));
        selectedDocumentIds.clear();
        pendingSelectedPath = null;
        globalSearchActive = false;
        searchAllStorage = false;
        categoryFilter = "all";
        if (searchField != null) {
            searchField.setText("");
        }
        showPage("storage");
    }

    private LinearLayout buildBottomNavigation() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(dp(6), dp(5), dp(6), dp(5));
        bar.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        bar.setClipChildren(true);
        bar.setClipToPadding(true);
        bar.setClipToOutline(true);
        bar.setElevation(dp(10));
        String[] pages = { "home", "storage", "recent", "settings" };
        String[] labels = { "Home", "Storage", "Recent", "Settings" };
        int[] icons = {
            R.drawable.nav_home,
            R.drawable.nav_storage,
            R.drawable.nav_recent,
            R.drawable.nav_settings
        };
        navigationItems.clear();
        navigationContainers.clear();
        for (int i = 0; i < pages.length; i++) {
            final String page = pages[i];
            LinearLayout container = new LinearLayout(this);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setGravity(Gravity.CENTER);
            ImageView icon = new ImageView(this);
            icon.setImageResource(icons[i]);
            container.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
            TextView item = makeText(labels[i], 10, R.color.secondary_text);
            item.setGravity(Gravity.CENTER);
            container.addView(item);
            container.setOnClickListener(view -> showPage(page));
            navigationItems.add(item);
            navigationContainers.add(container);
            bar.addView(container, new LinearLayout.LayoutParams(0, dp(50), 1));
        }
        return bar;
    }

    private LinearLayout buildFloatingTransferControls() {
        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(dp(6), dp(5), dp(6), dp(5));
        controls.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        controls.setElevation(dp(10));
        controls.setVisibility(View.GONE);
        floatingCopy = addFloatingTransferAction(controls, "Copy", () -> copySelection(false));
        floatingMove = addFloatingTransferAction(controls, "Move", () -> copySelection(true));
        floatingPaste = addFloatingTransferAction(controls, "Paste", this::pasteClipboard);
        return controls;
    }

    private TextView addFloatingTransferAction(
        LinearLayout parent, String label, Runnable action
    ) {
        TextView button = makeText(label, 12, R.color.primary_text);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(10), 0, dp(10), 0);
        button.setBackground(roundedBackground(
            getColor(R.color.glass_surface), dp(18)
        ));
        button.setOnClickListener(view -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)
        );
        params.setMargins(dp(2), 0, dp(2), 0);
        parent.addView(button, params);
        return button;
    }

    private void showPage(String page) {
        if (pageHost == null) {
            return;
        }
        if ("storage".equals(currentPage) && !"storage".equals(page)
            && homeCategoryNavigation) {
            resetHomeCategoryStorageState();
        }
        if ("disk-map".equals(currentPage) && storageMapCancelled != null) {
            storageMapCancelled.set(true);
        }
        currentPage = page;
        pageHost.removeAllViews();
        if ("home".equals(page)) {
            homePage = buildHomePage();
            pageHost.addView(homePage);
        } else if ("storage".equals(page)) {
            pageHost.addView(storagePageFrame);
            if (hasStorageAccess()) {
                refresh();
            }
        } else if ("recent".equals(page)) {
            pageHost.addView(buildRecentPage());
        } else if ("bookmarks".equals(page)) {
            pageHost.addView(buildBookmarksPage(false));
        } else if ("bookmarked-files".equals(page)) {
            pageHost.addView(buildBookmarksPage(true));
        } else if ("original-credits".equals(page)) {
            pageHost.addView(buildCreditsPage(
                "Original RustyFiles",
                new String[] { "RustyFiles project", "Developer · gelenmedya" },
                new String[] {
                    "https://github.com/gelenmedya/rustyfiles",
                    "https://github.com/gelenmedya"
                },
                new String[] { "Star on GitHub", "Buy Me a Coffee" },
                new String[] {
                    "https://github.com/gelenmedya/rustyfiles",
                    "https://www.buymeacoffee.com/ozerguzel"
                }
            ));
        } else if ("android-port-credits".equals(page)) {
            pageHost.addView(buildCreditsPage(
                "Android Port",
                new String[] { "Adesyaefull" },
                new String[] { "https://github.com/adesyaefull" },
                new String[] { "Star on GitHub", "Ko-fi" },
                new String[] {
                    "https://github.com/adesyaefull/rustyfiles-android",
                    "https://ko-fi.com/adesyae/goal?g=0"
                }
            ));
        } else if ("cloud".equals(page)) {
            pageHost.addView(buildMessagePage("Cloud",
                "No cloud accounts are connected. Local storage remains available from Storage."));
        } else if ("archive".equals(page)) {
            pageHost.addView(buildArchivePage());
        } else if ("disk-map".equals(page)) {
            pageHost.addView(buildStorageMapPage());
        } else {
            pageHost.addView(buildSettingsPage());
        }
        String[] pages = { "home", "storage", "recent", "settings" };
        for (int i = 0; i < navigationItems.size(); i++) {
            boolean settingsSubpage = "bookmarks".equals(page)
                || "bookmarked-files".equals(page)
                || "original-credits".equals(page)
                || "android-port-credits".equals(page);
            boolean selected = pages[i].equals(page)
                || ("disk-map".equals(page) && "home".equals(pages[i]))
                || (settingsSubpage && "settings".equals(pages[i]));
            navigationItems.get(i).setTextColor(getColor(
                selected ? R.color.primary_text : R.color.secondary_text
            ));
            navigationContainers.get(i).setBackground(selected
                ? navigationSelectionBackground()
                : null);
        }
    }

    private GradientDrawable navigationSelectionBackground() {
        GradientDrawable background = roundedBackground(
            getColor(R.color.selected_tab_fill), dp(17)
        );
        background.setStroke(dp(1), getColor(R.color.selected_tab_border));
        return background;
    }

    private LinearLayout buildMessagePage(String title, String message) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(10), dp(16), dp(24));
        page.addView(createPageHeader(title));
        TextView detail = makeText(message, 14, R.color.secondary_text);
        detail.setGravity(Gravity.CENTER);
        page.addView(detail, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));
        return page;
    }

    private LinearLayout buildSettingsPage() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(10), dp(16), dp(8));
        page.addView(createPageHeader("Settings"));

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 0, 0, dp(12));
        scroll.addView(content);

        TextView subtitle = makeText(
            "Storage permissions and file-manager preferences.",
            13, R.color.secondary_text
        );
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subtitleParams.setMargins(0, dp(4), 0, dp(24));
        content.addView(subtitle, subtitleParams);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(8), dp(8), dp(8), dp(8));
        panel.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        panelParams.setMargins(0, 0, 0, dp(12));
        content.addView(panel, panelParams);

        addSettingsRow(panel, "Manage storage access", R.drawable.icon_settings_access,
            this::requestStorageAccess);
        addSettingsDivider(panel);
        addSettingsRow(panel, "Browse bookmarked folders", R.drawable.icon_bookmark, () -> {
            showPage("bookmarks");
        });
        addSettingsDivider(panel);
        addSettingsRow(panel, "Browse bookmarked files",
            R.drawable.icon_bookmarked_file, () -> {
            showPage("bookmarked-files");
        });
        addSettingsDivider(panel);
        addSettingsRow(panel, "Storage locations", R.drawable.icon_settings_locations, () -> {
            showPage("storage");
            showLocations();
        });
        addSettingsDivider(panel);
        addSettingsRow(panel, "Customize app background",
            R.drawable.icon_settings_palette, this::showAppBackgroundOptions);

        TextView creditsHeading = makeText("About & credits", 16, R.color.primary_text);
        creditsHeading.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams creditsHeadingParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(42)
        );
        creditsHeadingParams.setMargins(0, dp(4), 0, dp(4));
        content.addView(creditsHeading, creditsHeadingParams);

        LinearLayout credits = new LinearLayout(this);
        credits.setOrientation(LinearLayout.VERTICAL);
        credits.setPadding(dp(8), dp(8), dp(8), dp(8));
        credits.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        content.addView(credits, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        addSettingsRow(credits, "Original credit & support",
            R.drawable.icon_settings_original_credit,
            () -> showPage("original-credits"));
        addSettingsDivider(credits);
        addSettingsRow(credits, "Android port credit & support",
            R.drawable.icon_settings_android_port,
            () -> showPage("android-port-credits"));

        page.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));
        return page;
    }

    private LinearLayout buildCreditsPage(
        String title,
        String[] creditLabels,
        String[] creditLinks,
        String[] supportLabels,
        String[] supportLinks
    ) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(10), dp(16), dp(8));

        LinearLayout header = createPageHeader(title);
        addHeaderIcon(header, android.R.drawable.ic_media_previous,
            "Back to Settings", () -> showPage("settings"));
        page.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(8), dp(8), dp(8), dp(8));
        panel.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        addCreditLinkGroup(panel, "Credit", creditLabels, creditLinks);
        addPanelDivider(panel);
        addCreditLinkGroup(panel, "Support", supportLabels, supportLinks);
        scroll.addView(panel);
        page.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));
        return page;
    }

    private void addCreditLinkGroup(
        LinearLayout panel, String heading, String[] labels, String[] links
    ) {
        TextView title = makeText(heading, 14, R.color.secondary_text);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(dp(10), dp(10), dp(10), dp(6));
        panel.addView(title);
        for (int i = 0; i < labels.length; i++) {
            if (i > 0) {
                addPanelDivider(panel);
            }
            String link = links[i];
            addPanelRow(panel, labels[i], creditIconResource(labels[i]), false,
                () -> openExternalLink(link), false);
        }
    }

    private void openExternalLink(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException exception) {
            showError("Could not open this link", exception);
        }
    }

    private void showAppBackgroundOptions() {
        String mode = getPreferences(MODE_PRIVATE)
            .getString(APP_BACKGROUND_MODE, BACKGROUND_MODE_HYPERGLASS);
        int selected = BACKGROUND_MODE_COLOR.equals(mode) ? 1
            : BACKGROUND_MODE_IMAGE.equals(mode) ? 2 : 0;
        String[] options = {
            "HyperGlass (default)", "Choose a color", "Choose an image"
        };
        showMenuDialog("App background", options, selected, choice -> {
            if (choice == 0) {
                restoreHyperGlassBackground();
            } else if (choice == 1) {
                showBackgroundColorOptions();
            } else {
                chooseBackgroundImage();
            }
        });
    }

    private void showBackgroundColorOptions() {
        String[] labels = {
            "AMOLED black", "Charcoal", "Midnight blue", "Deep purple", "Forest green",
            "Burgundy", "Slate", "Warm gray", "Soft light"
        };
        int[] colors = {
            Color.BLACK, Color.rgb(28, 31, 38), Color.rgb(18, 34, 58),
            Color.rgb(48, 31, 62), Color.rgb(28, 52, 43),
            Color.rgb(62, 30, 38), Color.rgb(42, 56, 66),
            Color.rgb(68, 62, 54), Color.rgb(210, 214, 220)
        };
        int selected = -1;
        if (BACKGROUND_MODE_COLOR.equals(getPreferences(MODE_PRIVATE)
            .getString(APP_BACKGROUND_MODE, BACKGROUND_MODE_HYPERGLASS))) {
            int currentColor = getPreferences(MODE_PRIVATE)
                .getInt(APP_BACKGROUND_COLOR, Color.TRANSPARENT);
            for (int i = 0; i < colors.length; i++) {
                if (colors[i] == currentColor) {
                    selected = i;
                    break;
                }
            }
        }
        showMenuDialog("Background color", labels, selected,
            choice -> setSolidAppBackground(colors[choice]));
    }

    private void setSolidAppBackground(int color) {
        releaseSavedBackgroundImagePermission();
        getPreferences(MODE_PRIVATE).edit()
            .putString(APP_BACKGROUND_MODE, BACKGROUND_MODE_COLOR)
            .putInt(APP_BACKGROUND_COLOR, color)
            .remove(APP_BACKGROUND_IMAGE_URI)
            .apply();
        applySavedAppBackground();
        Toast.makeText(this, "Background color updated", Toast.LENGTH_SHORT).show();
    }

    private void chooseBackgroundImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
            | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQUEST_BACKGROUND_IMAGE);
        } catch (ActivityNotFoundException exception) {
            showError("No image picker is available", exception);
        }
    }

    private void restoreHyperGlassBackground() {
        releaseSavedBackgroundImagePermission();
        getPreferences(MODE_PRIVATE).edit()
            .remove(APP_BACKGROUND_MODE)
            .remove(APP_BACKGROUND_COLOR)
            .remove(APP_BACKGROUND_IMAGE_URI)
            .apply();
        applySavedAppBackground();
        Toast.makeText(this, "HyperGlass background restored", Toast.LENGTH_SHORT).show();
    }

    private void releaseSavedBackgroundImagePermission() {
        String savedUri = getPreferences(MODE_PRIVATE)
            .getString(APP_BACKGROUND_IMAGE_URI, null);
        if (savedUri == null) {
            return;
        }
        try {
            getContentResolver().releasePersistableUriPermission(
                Uri.parse(savedUri), Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch (IllegalArgumentException | SecurityException exception) {
            showError("Could not release the previous background image", exception);
        }
    }

    private void applySavedAppBackground() {
        if (appBackgroundImage == null) {
            return;
        }
        android.content.SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        String mode = preferences.getString(
            APP_BACKGROUND_MODE, BACKGROUND_MODE_HYPERGLASS
        );
        appBackgroundImage.setImageDrawable(null);
        if (BACKGROUND_MODE_COLOR.equals(mode)) {
            appBackgroundDimOverlay.setVisibility(View.GONE);
            appBackgroundImage.setBackgroundColor(
                preferences.getInt(APP_BACKGROUND_COLOR, Color.BLACK)
            );
            appBackgroundImage.setVisibility(View.VISIBLE);
            return;
        }
        if (!BACKGROUND_MODE_IMAGE.equals(mode)) {
            appBackgroundDimOverlay.setVisibility(View.GONE);
            appBackgroundImage.setVisibility(View.GONE);
            appBackgroundImage.setBackgroundColor(Color.TRANSPARENT);
            return;
        }

        String savedUri = preferences.getString(APP_BACKGROUND_IMAGE_URI, null);
        if (savedUri == null) {
            showError("The saved background image is missing",
                new IOException("No image URI is saved"));
            return;
        }
        Uri uri;
        try {
            uri = Uri.parse(savedUri);
        } catch (IllegalArgumentException exception) {
            showError("The saved background image URI is invalid", exception);
            return;
        }
        appBackgroundImage.setBackgroundColor(Color.TRANSPARENT);
        appBackgroundImage.setVisibility(View.VISIBLE);
        appBackgroundDimOverlay.setVisibility(View.VISIBLE);
        fileExecutor.execute(() -> {
            Bitmap bitmap;
            try {
                bitmap = decodeBackgroundImage(uri);
            } catch (IOException | SecurityException exception) {
                runOnUiThread(() -> showError("Could not load the background image", exception));
                return;
            }
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()
                    || !BACKGROUND_MODE_IMAGE.equals(preferences.getString(
                        APP_BACKGROUND_MODE, BACKGROUND_MODE_HYPERGLASS))
                    || !savedUri.equals(preferences.getString(APP_BACKGROUND_IMAGE_URI, null))) {
                    bitmap.recycle();
                    return;
                }
                appBackgroundImage.setImageBitmap(bitmap);
            });
        });
    }

    private Bitmap decodeBackgroundImage(Uri uri) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IOException("The selected image could not be opened");
            }
            BitmapFactory.decodeStream(input, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw new IOException("The selected file is not a readable image");
        }

        int targetWidth = Math.max(1, getResources().getDisplayMetrics().widthPixels);
        int targetHeight = Math.max(1, getResources().getDisplayMetrics().heightPixels);
        int sampleSize = 1;
        while (bounds.outWidth / sampleSize > targetWidth * 2
            || bounds.outHeight / sampleSize > targetHeight * 2) {
            sampleSize *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IOException("The selected image could not be reopened");
            }
            Bitmap bitmap = BitmapFactory.decodeStream(input, null, options);
            if (bitmap == null) {
                throw new IOException("The selected image could not be decoded");
            }
            return bitmap;
        }
    }

    private void addSettingsRow(
        LinearLayout panel, String label, int iconResource, Runnable onClick
    ) {
        addPanelRow(panel, label, iconResource, false, onClick, false);
    }

    private LinearLayout addPanelRow(
        LinearLayout panel,
        String label,
        int iconResource,
        boolean selected,
        Runnable onClick
    ) {
        return addPanelRow(panel, label, iconResource, selected, onClick, true);
    }

    private LinearLayout addPanelRow(
        LinearLayout panel,
        String label,
        int iconResource,
        boolean selected,
        Runnable onClick,
        boolean iconSurface
    ) {
        return addPanelRow(panel, label, iconResource, selected, onClick, iconSurface, true);
    }

    private LinearLayout addPanelRow(
        LinearLayout panel,
        String label,
        int iconResource,
        boolean selected,
        Runnable onClick,
        boolean iconSurface,
        boolean showIndicator
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(6), dp(8), dp(6));
        row.setMinimumHeight(dp(64));
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconResource);
        if (!hasIntrinsicIconColor(iconResource)) {
            icon.setColorFilter(getColor(R.color.primary_text));
        }
        int iconSize = iconSurface ? 42 : 52;
        int iconPadding = iconSurface ? 10 : 9;
        icon.setPadding(dp(iconPadding), dp(iconPadding), dp(iconPadding), dp(iconPadding));
        if (iconSurface) {
            icon.setBackground(roundedBackground(getColor(R.color.glass_surface), dp(21)));
        }
        row.addView(icon, new LinearLayout.LayoutParams(dp(iconSize), dp(iconSize)));

        TextView text = makeText(label, 15, R.color.primary_text);
        text.setSingleLine(true);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        );
        textParams.setMargins(dp(12), 0, dp(8), 0);
        row.addView(text, textParams);
        if (showIndicator) {
            TextView indicator = makeText(selected ? "✓" : "›",
                selected ? 18 : 28,
                selected ? R.color.rusty_orange : R.color.secondary_text);
            indicator.setGravity(Gravity.CENTER);
            row.addView(indicator, new LinearLayout.LayoutParams(dp(28), dp(42)));
        }

        row.setBackground(new android.graphics.drawable.RippleDrawable(
            ColorStateList.valueOf(getColor(R.color.rusty_orange_light)),
            selected
                ? roundedFill(getColor(R.color.selected_tab_fill), dp(22))
                : new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT),
            roundedBackground(Color.WHITE, dp(22))
        ));
        if (onClick != null) {
            row.setOnClickListener(view -> onClick.run());
        }
        panel.addView(row, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(64)
        ));
        return row;
    }

    private void addSettingsDivider(LinearLayout panel) {
        addPanelDivider(panel);
    }

    private void addPanelDivider(LinearLayout panel) {
        View divider = new View(this);
        divider.setBackgroundColor(getColor(R.color.glass_border));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
        );
        params.setMargins(dp(62), 0, dp(8), 0);
        panel.addView(divider, params);
    }

    private View buildRecentPage() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(10), dp(16), dp(8));
        LinearLayout title = createPageHeader("Recent Files");
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48)
        );
        titleParams.setMargins(0, 0, 0, dp(14));
        root.addView(title, titleParams);

        FrameLayout panel = new FrameLayout(this);
        panel.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        panel.setClipChildren(true);
        panel.setClipToPadding(true);
        panel.setClipToOutline(true);
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        );
        root.addView(panel, panelParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(8), dp(4), dp(8), dp(4));
        populateRecentRows(rows, 30);
        scroll.addView(rows, new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        panel.addView(scroll, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        return root;
    }

    private void addRecentFileRows(LinearLayout parent, int limit) {
        FrameLayout panel = new FrameLayout(this);
        panel.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        panel.setClipToOutline(true);
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        );
        panel.setMinimumHeight(dp(72));
        panelParams.setMargins(0, dp(2), 0, 0);
        parent.addView(panel, panelParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(8), dp(4), dp(8), dp(4));
        populateRecentRows(rows, limit);
        scroll.addView(rows, new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        panel.addView(scroll, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    private void populateRecentRows(LinearLayout panel, int limit) {
        List<File> files = recentFiles();
        if (files.isEmpty()) {
            TextView empty = makeText(
                "Files you open will appear here.",
                13, R.color.secondary_text
            );
            empty.setPadding(dp(14), dp(18), dp(14), dp(18));
            panel.addView(empty);
            return;
        }
        int count = Math.min(limit, files.size());
        for (int i = 0; i < count; i++) {
            File file = files.get(i);
            if (i > 0) {
                View divider = new View(this);
                divider.setBackgroundColor(getColor(R.color.glass_border));
                LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
                );
                dividerParams.setMargins(dp(60), 0, dp(8), 0);
                panel.addView(divider, dividerParams);
            }
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(6), dp(10), dp(6));
            ImageView icon = new ImageView(this);
            icon.setImageResource(recentFileIcon(file));
            row.addView(icon, new LinearLayout.LayoutParams(dp(32), dp(32)));
            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            details.setPadding(dp(10), 0, 0, 0);
            TextView name = makeText(file.getName(), 14, R.color.primary_text);
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            details.addView(name);
            details.addView(makeText(
                formatSize(file.length()) + " · " + formatDate(file.lastModified()),
                11, R.color.secondary_text
            ));
            row.addView(details, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
            ));
            row.setOnClickListener(view -> previewEntry(new Entry(
                file.getAbsolutePath(), file.getName(), mimeType(file),
                file.length(), file.lastModified()
            )));
            row.setOnLongClickListener(view -> {
                showEntryActions(new Entry(
                    file.getAbsolutePath(), file.getName(), mimeType(file),
                    file.length(), file.lastModified()
                ));
                return true;
            });
            row.setBackground(new android.graphics.drawable.RippleDrawable(
                ColorStateList.valueOf(getColor(R.color.rusty_orange_light)),
                new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT),
                roundedBackground(Color.WHITE, dp(16))
            ));
            panel.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(58)
            ));
        }
    }

    private int recentFileIcon(File file) {
        return fileIconResource(file.getName());
    }

    private int fileIconResource(String name) {
        String lowerName = name.toLowerCase(Locale.ROOT);
        String fileExtension = extension(lowerName);
        if ("nomedia".equals(fileExtension)) {
            return R.drawable.icon_system;
        }
        if ("apk".equals(fileExtension)) {
            return R.drawable.icon_app;
        }
        if ("lnk|url|webloc|desktop".contains("|" + fileExtension + "|")) {
            return R.drawable.icon_bookmark;
        }
        if (isArchiveFilename(lowerName)) {
            return lowerName.endsWith(".rar") || lowerName.endsWith(".rar.001")
                ? R.drawable.icon_archive_rar : R.drawable.icon_archive_zip;
        }
        if ("db|sqlite|sqlite3|db3".contains("|" + fileExtension + "|")) {
            return R.drawable.icon_database;
        }
        if ("csv|tsv|xls|xlsx|ods|numbers".contains("|" + fileExtension + "|")) {
            return R.drawable.icon_data;
        }
        if ("json|jsonc|json5|js|mjs|cjs|ts|tsx|jsx|rs|c|h|cpp|hpp|cc|cs|java|kt|go|py|rb|php|css|scss|html|htm|sql|sh|bash|ps1"
            .contains("|" + fileExtension + "|")) {
            return R.drawable.icon_code;
        }
        if (IMAGE_EXTENSIONS.contains("|" + fileExtension + "|")) {
            return "png".equals(fileExtension)
                ? R.drawable.icon_image_png : R.drawable.icon_images;
        }
        if (AUDIO_EXTENSIONS.contains("|" + fileExtension + "|")) {
            return R.drawable.icon_audio;
        }
        if (VIDEO_EXTENSIONS.contains("|" + fileExtension + "|")) {
            return R.drawable.icon_video;
        }
        return R.drawable.icon_document;
    }

    private void addHeaderIcon(
        LinearLayout parent, int resource, String description, Runnable action
    ) {
        ImageView icon = new ImageView(this);
        icon.setImageResource(resource);
        icon.setColorFilter(getColor(R.color.secondary_text));
        icon.setContentDescription(description);
        icon.setPadding(dp(9), dp(9), dp(9), dp(9));
        icon.setBackground(roundedBackground(getColor(R.color.card_background), dp(20)));
        icon.setOnClickListener(view -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(38), dp(38));
        params.setMargins(dp(4), 0, 0, 0);
        parent.addView(icon, params);
    }

    private void addVolumeDetails(LinearLayout parent, File volume, String label) {
        long total = volume.getTotalSpace();
        long free = volume.getUsableSpace();
        long used = Math.max(0, total - free);
        parent.addView(makeText(label, 12, R.color.primary_text));
        parent.addView(makeText(
            formatSize(used) + " / " + formatSize(total) + " used",
            11, R.color.secondary_text
        ));
        ProgressBar progress = new ProgressBar(
            this, null, android.R.attr.progressBarStyleHorizontal
        );
        progress.setMax(100);
        progress.setProgress(total <= 0 ? 0
            : (int) Math.min(100, used * 100.0 / total));
        parent.addView(progress, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(7)
        ));
    }

    private List<File> removableStorageRoots(File primary) {
        List<File> roots = new ArrayList<>();
        File[] appDirectories = getExternalFilesDirs(null);
        if (appDirectories == null) {
            return roots;
        }
        try {
            String primaryPath = primary.getCanonicalPath();
            for (File appDirectory : appDirectories) {
                if (appDirectory == null) {
                    continue;
                }
                File root = appDirectory;
                for (int level = 0; level < 4 && root != null; level++) {
                    root = root.getParentFile();
                }
                if (root == null || !root.isDirectory() || !root.canRead()
                    || root.getCanonicalPath().equals(primaryPath)) {
                    continue;
                }
                String path = root.getCanonicalPath();
                boolean seen = false;
                for (File existing : roots) {
                    if (existing.getCanonicalPath().equals(path)) {
                        seen = true;
                        break;
                    }
                }
                if (!seen) {
                    roots.add(root);
                }
            }
        } catch (IOException | SecurityException exception) {
            status.setText("Could not inspect removable storage: " + exception.getMessage());
        }
        return roots;
    }

    private List<File> recentFiles() {
        Set<String> paths = getPreferences(MODE_PRIVATE)
            .getStringSet(RECENT_FILES, new LinkedHashSet<>());
        List<File> files = new ArrayList<>();
        for (String path : paths) {
            File file = new File(path);
            if (file.isFile() && file.canRead()) {
                files.add(file);
            }
        }
        files.sort((left, right) -> Long.compare(right.lastModified(), left.lastModified()));
        return files;
    }

    private LinearLayout createCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(roundedBackground(getColor(R.color.card_background), dp(14)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(4), 0, dp(8));
        card.setLayoutParams(params);
        return card;
    }

    private TextView makeText(String text, int size, int colorResource) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(getColor(colorResource));
        return view;
    }

    private void addSectionHeading(
        LinearLayout parent, String title, String action, Runnable onAction
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = makeText(title, 16, R.color.primary_text);
        label.setTypeface(null, android.graphics.Typeface.BOLD);
        label.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(label, new LinearLayout.LayoutParams(0, dp(34), 1));
        TextView seeAll = makeText(action, 12, R.color.rusty_orange);
        seeAll.setGravity(Gravity.CENTER_VERTICAL);
        seeAll.setOnClickListener(view -> onAction.run());
        row.addView(seeAll);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(34)
        );
        rowParams.setMargins(0, dp(5), 0, dp(2));
        parent.addView(row, rowParams);
    }

    private void addCategoryTile(
        LinearLayout row, String label, int iconResource, String category
    ) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(4), dp(8), dp(4), dp(8));
        tile.setBackground(new RippleDrawable(
            ColorStateList.valueOf(getColor(R.color.rusty_orange_light)),
            new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT),
            roundedFill(Color.WHITE, dp(18))
        ));
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconResource);
        tile.addView(icon, new LinearLayout.LayoutParams(dp(30), dp(30)));
        TextView text = makeText(label, 11, R.color.primary_text);
        text.setGravity(Gravity.CENTER);
        tile.addView(text);
        tile.setOnClickListener(view -> navigateToCategory(category));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(72), 1);
        params.setMargins(dp(2), dp(2), dp(2), dp(4));
        row.addView(tile, params);
    }

    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius);
        background.setStroke(dp(1), getColor(R.color.glass_border));
        return background;
    }

    private GradientDrawable roundedFill(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius);
        return background;
    }

    private void navigateToCategory(String category) {
        homeCategoryNavigation = true;
        if (!tabs.isEmpty()) {
            activeTab = 0;
            BrowserTab tab = activeTab();
            File root = Environment.getExternalStorageDirectory();
            tab.folder = new Folder(root.getAbsolutePath(), "Internal storage");
            tab.parents.clear();
        }
        globalSearchActive = false;
        searchAllStorage = false;
        clearStorageSearchField();
        updateSearchScopeIcon();
        if ("downloads".equals(category) && !tabs.isEmpty()) {
            File downloads = new File(
                Environment.getExternalStorageDirectory(), Environment.DIRECTORY_DOWNLOADS
            );
            if (downloads.isDirectory()) {
                BrowserTab tab = activeTab();
                tab.parents.addLast(tab.folder);
                tab.folder = new Folder(downloads.getAbsolutePath(), "Downloads");
                categoryFilter = "all";
            } else {
                categoryFilter = category;
            }
        } else {
            categoryFilter = category;
        }
        renderFilterChips();
        showPage("storage");
    }

    private void resetHomeCategoryStorageState() {
        homeCategoryNavigation = false;
        categoryFilter = "all";
        globalSearchActive = false;
        searchAllStorage = false;
        selectedDocumentIds.clear();
        pendingSelectedPath = null;
        if (!tabs.isEmpty()) {
            activeTab = 0;
            BrowserTab tab = activeTab();
            File root = Environment.getExternalStorageDirectory();
            tab.folder = new Folder(root.getAbsolutePath(), "Internal storage");
            tab.parents.clear();
        }
        clearStorageSearchField();
        renderFilterChips();
        updateSearchScopeIcon();
        updateActionBars();
    }

    private void clearStorageSearchField() {
        if (searchField == null || searchField.length() == 0) {
            return;
        }
        suppressSearchTextRefresh = true;
        try {
            searchField.setText("");
        } finally {
            suppressSearchTextRefresh = false;
        }
    }

    private void renderFilterChips() {
        if (filterChipContainer == null) {
            return;
        }
        filterChipContainer.removeAllViews();
        addFilterChip("All", "all");
        addFilterChip("Folders", "folders");
        addFilterChip("RAR/Zip", "archives");
        addFilterChip("APK", "apps");
        addFilterChip("Documents", "documents");
        addFilterChip("Media", "media");
    }

    private void addFilterChip(String label, String category) {
        boolean selected = categoryFilter.equals(category);
        if (filterChipContainer.getChildCount() > 0) {
            View divider = new View(this);
            divider.setBackgroundColor(Color.argb(105, 255, 255, 255));
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                dp(1), dp(18)
            );
            dividerParams.setMargins(dp(2), 0, dp(2), 0);
            filterChipContainer.addView(divider, dividerParams);
        }
        TextView chip = makeText(label, 12, R.color.primary_text);
        chip.setTextColor(Color.WHITE);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(8), 0, dp(8), 0);
        chip.setBackground(storageTabBackground(selected));
        chip.setOnClickListener(view -> {
            categoryFilter = category;
            renderFilterChips();
            refresh();
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(28)
        );
        filterChipContainer.addView(chip, params);
    }

    private boolean matchesCategory(Entry entry, String category) {
        if ("all".equals(category)) {
            return true;
        }
        if ("folders".equals(category)) {
            return entry.isDirectory();
        }
        if ("downloads".equals(category)) {
            String downloadsPath = new File(
                Environment.getExternalStorageDirectory(), Environment.DIRECTORY_DOWNLOADS
            ).getAbsolutePath();
            String entryPath = new File(entry.documentId).getAbsolutePath();
            return entryPath.equals(downloadsPath)
                || entryPath.startsWith(downloadsPath + File.separator);
        }
        if (entry.isDirectory()) {
            return false;
        }
        String extension = "|" + extension(entry.name).toLowerCase(Locale.ROOT) + "|";
        if ("archives".equals(category)) {
            return isArchive(entry);
        }
        if ("apps".equals(category)) {
            return "|apk|".equals(extension);
        }
        if ("documents".equals(category)) {
            return (TEXT_EXTENSIONS + "|pdf|doc|docx|odt|rtf|xls|xlsx|ppt|pptx|")
                .contains(extension);
        }
        if ("media".equals(category)) {
            return isImageEntry(entry) || isAudioEntry(entry) || isVideoEntry(entry);
        }
        if ("images".equals(category)) {
            return IMAGE_EXTENSIONS.contains(extension);
        }
        if ("audio".equals(category)) {
            return isAudioEntry(entry);
        }
        if ("videos".equals(category)) {
            return isVideoEntry(entry);
        }
        return false;
    }

    private boolean isAudioEntry(Entry entry) {
        String fileExtension = extension(entry.name).toLowerCase(Locale.ROOT);
        return (entry.mimeType != null && entry.mimeType.startsWith("audio/"))
            || AUDIO_EXTENSIONS.contains("|" + fileExtension + "|");
    }

    private String categoryDisplayName(String category) {
        switch (category) {
            case "archives":
                return "Archives";
            case "apps":
                return "APK files";
            case "documents":
                return "Documents";
            case "images":
                return "Images";
            case "audio":
                return "Audio";
            case "videos":
                return "Videos";
            case "media":
                return "Media";
            case "folders":
                return "Folders";
            default:
                return "Files";
        }
    }

    private boolean isArchive(Entry entry) {
        return isArchiveFilename(entry.name);
    }

    private boolean isArchiveFilename(String value) {
        String name = value.toLowerCase(Locale.ROOT);
        if (name.endsWith(".apk")) {
            return false;
        }
        String[] suffixes = {
            ".zip", ".rar", ".7z", ".tar", ".tar.gz", ".tgz", ".tar.xz",
            ".txz", ".tar.zst", ".tzst", ".tar.bz2", ".tbz2", ".tbz",
            ".nupkg", ".vsix", ".jar", ".iso", ".gz", ".xz", ".zst",
            ".bz2", ".cbz", ".cbr", ".cb7", ".cbt",
            ".zip.001", ".7z.001", ".001"
        };
        for (String suffix : suffixes) {
            if (name.endsWith(suffix)) {
                return true;
            }
        }
        return name.matches(".*\\.r\\d{2,}$");
    }

    private void showArchivePreview(Entry entry) {
        archiveEntry = entry;
        archivePrefix = "";
        rememberRecent(new File(entry.documentId));
        showPage("archive");
    }

    private LinearLayout buildArchivePage() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(10), dp(16), dp(8));

        LinearLayout header = createPageHeader("Archive Preview");
        addHeaderIcon(header, android.R.drawable.ic_menu_close_clear_cancel,
            "Close archive preview", this::navigateArchiveBack);
        page.addView(header);

        TextView archiveLocation = makeText(
            archiveEntry == null ? "" : archiveEntry.name + archivePrefix,
            12, R.color.secondary_text
        );
        archiveLocation.setSingleLine(true);
        archiveLocation.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        archiveLocation.setGravity(Gravity.CENTER_VERTICAL);
        archiveLocation.setPadding(dp(6), 0, dp(6), 0);
        page.addView(archiveLocation, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(38)
        ));

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(4), dp(6), dp(4), dp(10));

        LinearLayout summary = createCard();
        summary.setOrientation(LinearLayout.HORIZONTAL);
        summary.setGravity(Gravity.CENTER_VERTICAL);
        summary.setPadding(dp(16), dp(14), dp(16), dp(14));
        ImageView archiveIcon = new ImageView(this);
        archiveIcon.setImageDrawable(new ActionIconDrawable(
            ICON_ARCHIVE, Color.rgb(217, 85, 39)
        ));
        summary.addView(archiveIcon, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout summaryDetails = new LinearLayout(this);
        summaryDetails.setOrientation(LinearLayout.VERTICAL);
        summaryDetails.setPadding(dp(14), 0, 0, 0);
        TextView archiveName = makeText(
            archiveEntry == null ? "" : archiveEntry.name, 15, R.color.primary_text
        );
        archiveName.setTypeface(null, android.graphics.Typeface.BOLD);
        archiveName.setSingleLine(true);
        archiveName.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        summaryDetails.addView(archiveName);
        File archiveFile = archiveEntry == null ? null : new File(archiveEntry.documentId);
        summaryDetails.addView(makeText(
            archiveFile == null ? "" : formatSize(archiveFile.length())
                + " · " + archiveFormatLabel(archiveEntry.name),
            12, R.color.secondary_text
        ));
        TextView archiveDescription = makeText(
            "Tap a file to preview it, or choose an extraction action.",
            12, R.color.secondary_text
        );
        archiveDescription.setPadding(0, dp(5), 0, 0);
        summaryDetails.addView(archiveDescription);
        summary.addView(summaryDetails, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        ));
        content.addView(summary);

        TextView contentsHeading = makeText("Archive Contents", 16, R.color.primary_text);
        contentsHeading.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams contentsHeadingParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(42)
        );
        contentsHeadingParams.topMargin = dp(8);
        content.addView(contentsHeading, contentsHeadingParams);
        archiveContents = new LinearLayout(this);
        archiveContents.setOrientation(LinearLayout.VERTICAL);
        archiveContents.setPadding(dp(14), dp(12), dp(14), dp(12));
        archiveContents.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        content.addView(archiveContents);

        TextView destinationLabel = makeText(
            "Extract destination", 12, R.color.secondary_text
        );
        LinearLayout.LayoutParams destinationLabelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(34)
        );
        destinationLabelParams.topMargin = dp(8);
        content.addView(destinationLabel, destinationLabelParams);
        extractionDestination = new EditText(this);
        extractionDestination.setSingleLine(true);
        extractionDestination.setTextColor(getColor(R.color.primary_text));
        extractionDestination.setHintTextColor(getColor(R.color.secondary_text));
        extractionDestination.setPadding(dp(12), 0, dp(10), 0);
        extractionDestination.setBackground(roundedBackground(
            getColor(R.color.card_background), dp(18)
        ));
        if (archiveEntry != null) {
            File archiveParent = new File(archiveEntry.documentId).getParentFile();
            extractionDestination.setText(
                archiveParent == null ? "" : archiveParent.getAbsolutePath()
            );
        }
        android.graphics.drawable.Drawable destinationIcon =
            getDrawable(R.drawable.folder_icon).mutate();
        destinationIcon.setColorFilter(getColor(R.color.category_document),
            android.graphics.PorterDuff.Mode.SRC_IN);
        destinationIcon.setBounds(0, 0, dp(22), dp(22));
        extractionDestination.setCompoundDrawablesRelative(
            destinationIcon, null, null, null
        );
        extractionDestination.setCompoundDrawablePadding(dp(10));
        LinearLayout destinationRow = new LinearLayout(this);
        destinationRow.setGravity(Gravity.CENTER_VERTICAL);
        destinationRow.addView(extractionDestination, new LinearLayout.LayoutParams(
            0, dp(44), 1
        ));
        Button browseDestination = new Button(this);
        browseDestination.setText("Browse");
        browseDestination.setMinWidth(dp(88));
        styleButton(browseDestination, dp(22), dp(44));
        Drawable browseIcon = new ActionIconDrawable(
            ICON_FOLDER_SEARCH, getColor(R.color.category_document)
        );
        int browseIconSize = dp(20);
        browseIcon.setBounds(0, 0, browseIconSize, browseIconSize);
        browseDestination.setCompoundDrawablesRelative(browseIcon, null, null, null);
        browseDestination.setCompoundDrawablePadding(dp(6));
        browseDestination.setOnClickListener(view -> {
            File current = new File(extractionDestination.getText().toString());
            File start = current.isDirectory() ? current
                : current.getParentFile() == null
                    ? Environment.getExternalStorageDirectory() : current.getParentFile();
            showFolderPicker(start, folder ->
                extractionDestination.setText(folder.getAbsolutePath()));
        });
        LinearLayout.LayoutParams browseParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)
        );
        browseParams.setMargins(dp(6), 0, 0, 0);
        destinationRow.addView(browseDestination, browseParams);
        content.addView(destinationRow);

        LinearLayout extractPresets = new LinearLayout(this);
        addArchiveAction(extractPresets, ICON_EXTRACT, Color.rgb(52, 199, 89),
            "Extract here", () -> {
                if (archiveEntry != null) {
                    extractArchiveTo(
                        archiveEntry, new File(extractionDestination.getText().toString())
                    );
                }
            });
        addArchiveAction(extractPresets, ICON_ARCHIVE, Color.rgb(48, 190, 221),
            "To archive folder", () -> {
                if (archiveEntry != null) {
                    File destination = archiveDestination(archiveEntry);
                    extractionDestination.setText(destination.getAbsolutePath());
                    extractArchiveTo(archiveEntry, destination);
                }
            });
        LinearLayout.LayoutParams extractPresetsParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(54)
        );
        extractPresetsParams.topMargin = dp(12);
        content.addView(extractPresets, extractPresetsParams);

        Button openArchive = createArchiveActionButton(
            ICON_EXTERNAL, getColor(R.color.category_image),
            "Open with archive app", true,
            () -> {
                if (archiveEntry != null) {
                    openWith(archiveEntry);
                }
            }
        );
        LinearLayout.LayoutParams openArchiveParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(54)
        );
        openArchiveParams.topMargin = dp(8);
        content.addView(openArchive, openArchiveParams);

        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));
        loadArchiveContents(archiveEntry);
        return page;
    }

    private void navigateArchiveBack() {
        if (archivePrefix.isEmpty()) {
            showPage("storage");
            return;
        }
        String withoutSlash = archivePrefix.substring(0, archivePrefix.length() - 1);
        int parentSlash = withoutSlash.lastIndexOf('/');
        archivePrefix = parentSlash < 0
            ? "" : withoutSlash.substring(0, parentSlash + 1);
        showPage("archive");
    }

    private String archiveFormatLabel(String filename) {
        String lowerName = filename.toLowerCase(Locale.ROOT);
        String[] compoundExtensions = {
            ".tar.gz", ".tar.xz", ".tar.zst", ".tar.bz2", ".zip.001", ".7z.001"
        };
        for (String extension : compoundExtensions) {
            if (lowerName.endsWith(extension)) {
                return extension.substring(1).toUpperCase(Locale.ROOT) + " Archive";
            }
        }
        String suffix = extension(filename);
        if (suffix.matches("r\\d{2,}")) {
            return "RAR Archive";
        }
        return (suffix.isEmpty() ? "File" : suffix.toUpperCase(Locale.ROOT)) + " Archive";
    }

    private void addArchiveAction(
        LinearLayout row, int icon, int iconColor, String label,
        Runnable action
    ) {
        row.addView(createArchiveActionButton(
            icon, iconColor, label, true, action
        ),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
    }

    private Button createArchiveActionButton(
        int icon, int iconColor, String label, boolean centered,
        Runnable action
    ) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(14);
        button.setSingleLine(true);
        styleButton(button, dp(22), dp(50));
        Drawable iconDrawable = new ActionIconDrawable(icon, iconColor);
        int iconSize = dp(20);
        iconDrawable.setBounds(0, 0, iconSize, iconSize);
        button.setCompoundDrawablesRelative(iconDrawable, null, null, null);
        button.setCompoundDrawablePadding(dp(8));
        button.setGravity(centered ? Gravity.CENTER : Gravity.CENTER_VERTICAL);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private void showArchiveContentsNotice(String message, String detail) {
        archiveContents.removeAllViews();
        LinearLayout notice = new LinearLayout(this);
        notice.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = new ImageView(this);
        icon.setImageResource(android.R.drawable.ic_dialog_info);
        icon.setColorFilter(getColor(R.color.category_folder));
        notice.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(12), 0, 0, 0);
        labels.addView(makeText(message, 13, R.color.primary_text));
        if (detail != null && !detail.trim().isEmpty()) {
            TextView detailText = makeText(detail, 12, R.color.secondary_text);
            detailText.setPadding(0, dp(4), 0, 0);
            labels.addView(detailText);
        }
        notice.addView(labels, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        ));
        archiveContents.addView(notice);
    }

    private void loadArchiveContents(Entry entry) {
        if (entry == null) {
            return;
        }
        if (!"zip".equalsIgnoreCase(extension(entry.name))) {
            loadNativeArchiveContents(entry, archivePrefix);
            return;
        }
        archiveContents.addView(makeText("Loading archive contents...",
            13, R.color.secondary_text));
        String prefix = archivePrefix;
        fileExecutor.execute(() -> {
            Map<String, ArchiveMember> children = new LinkedHashMap<>();
            boolean truncated = false;
            try (ZipFile zip = new ZipFile(entry.documentId)) {
                Enumeration<? extends ZipEntry> archiveEntries = zip.entries();
                while (archiveEntries.hasMoreElements()) {
                    ZipEntry zipEntry = archiveEntries.nextElement();
                    String memberPath = zipEntry.getName().replace('\\', '/');
                    if (!memberPath.startsWith(prefix)
                        || memberPath.length() <= prefix.length()) {
                        continue;
                    }
                    String remainder = memberPath.substring(prefix.length());
                    int slash = remainder.indexOf('/');
                    if (slash >= 0) {
                        String name = remainder.substring(0, slash);
                        String path = prefix + name + "/";
                        children.putIfAbsent(path, new ArchiveMember(path, name, 0, true));
                    } else if (!zipEntry.isDirectory()) {
                        children.put(memberPath, new ArchiveMember(
                            memberPath, remainder, zipEntry.getSize(), false
                        ));
                    }
                    if (children.size() >= 200) {
                        truncated = true;
                        break;
                    }
                }
            } catch (IOException exception) {
                runOnUiThread(() -> {
                    if (currentPage.equals("archive") && archiveEntry == entry) {
                        showArchiveContentsNotice(
                            "Could not read this archive.",
                            exception.getMessage() == null
                                ? "Try opening it with a compatible Android archive app."
                                : exception.getMessage()
                                    + "\nTry opening it with a compatible Android archive app."
                        );
                    }
                });
                return;
            }
            boolean hasMore = truncated;
            runOnUiThread(() -> {
                if (!currentPage.equals("archive") || archiveEntry != entry
                    || !archivePrefix.equals(prefix)) {
                    return;
                }
                archiveContents.removeAllViews();
                if (children.isEmpty()) {
                    archiveContents.addView(makeText(
                        "This archive is empty.", 13, R.color.secondary_text
                    ));
                    return;
                }
                for (ArchiveMember member : children.values()) {
                    addArchiveMemberRow(member);
                }
                if (hasMore) {
                    archiveContents.addView(makeText(
                        "Showing the first 200 entries.",
                        12, R.color.secondary_text
                    ));
                }
            });
        });
    }

    private void loadNativeArchiveContents(Entry entry, String prefix) {
        archiveContents.addView(makeText("Loading archive contents...",
            13, R.color.secondary_text));
        fileExecutor.execute(() -> {
            Map<String, ArchiveMember> children = new LinkedHashMap<>();
            boolean truncated = false;
            try {
                org.json.JSONArray members = NativeArchive.list(entry.documentId);
                for (int i = 0; i < members.length(); i++) {
                    org.json.JSONObject object = members.getJSONObject(i);
                    String memberPath = object.getString("path").replace('\\', '/');
                    if (!memberPath.startsWith(prefix)
                        || memberPath.length() <= prefix.length()) {
                        continue;
                    }
                    String remainder = memberPath.substring(prefix.length());
                    int slash = remainder.indexOf('/');
                    if (slash >= 0) {
                        String name = remainder.substring(0, slash);
                        String path = prefix + name + "/";
                        children.putIfAbsent(path, new ArchiveMember(path, name, 0, true));
                    } else {
                        boolean directory = object.optBoolean("directory");
                        children.putIfAbsent(memberPath, new ArchiveMember(
                            directory && !memberPath.endsWith("/")
                                ? memberPath + "/" : memberPath,
                            remainder,
                            object.optLong("size"),
                            directory
                        ));
                    }
                    if (children.size() >= 200) {
                        truncated = true;
                        break;
                    }
                }
            } catch (IOException | org.json.JSONException | UnsatisfiedLinkError exception) {
                runOnUiThread(() -> {
                    if (currentPage.equals("archive") && archiveEntry == entry) {
                        showArchiveContentsNotice(
                            "This archive format needs a compatible Android archive app to inspect.",
                            exception.getMessage()
                        );
                    }
                });
                return;
            }
            boolean hasMore = truncated;
            runOnUiThread(() -> {
                if (!currentPage.equals("archive") || archiveEntry != entry
                    || !archivePrefix.equals(prefix)) {
                    return;
                }
                archiveContents.removeAllViews();
                if (children.isEmpty()) {
                    archiveContents.addView(makeText(
                        "This archive is empty.", 13, R.color.secondary_text
                    ));
                    return;
                }
                for (ArchiveMember member : children.values()) {
                    addArchiveMemberRow(member);
                }
                if (hasMore) {
                    archiveContents.addView(makeText(
                        "Showing the first 200 entries.",
                        12, R.color.secondary_text
                    ));
                }
            });
        });
    }

    private void addArchiveMemberRow(ArchiveMember member) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(6), dp(10), dp(6));
        row.setBackground(roundedBackground(getColor(R.color.card_background), dp(10)));
        ImageView icon = new ImageView(this);
        icon.setImageResource(member.directory
            ? R.drawable.folder_icon : fileIconResource(member.name));
        row.addView(icon, new LinearLayout.LayoutParams(dp(28), dp(28)));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(10), 0, 0, 0);
        labels.addView(makeText(member.name, 13, R.color.primary_text));
        labels.addView(makeText(member.directory
            ? "Folder" : formatSize(Math.max(0, member.size)),
            11, R.color.secondary_text));
        row.addView(labels);
        row.setOnClickListener(view -> {
            if (member.directory) {
                archivePrefix = member.path;
                showPage("archive");
            } else {
                extractArchiveMemberAndOpen(archiveEntry, member);
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(2), 0, dp(2));
        archiveContents.addView(row, params);
    }

    private void extractArchiveMemberAndOpen(Entry archive, ArchiveMember member) {
        fileExecutor.execute(() -> {
            File root = new File(getCacheDir(), "archive-preview");
            File output = new File(root, member.path);
            try {
                String rootPath = root.getCanonicalPath() + File.separator;
                String outputPath = output.getCanonicalPath();
                if (!outputPath.startsWith(rootPath)) {
                    throw new IOException("Archive contains an unsafe path");
                }
                File parent = output.getParentFile();
                if (parent == null || (!parent.isDirectory() && !parent.mkdirs())) {
                    throw new IOException("Could not prepare the preview file");
                }
                if ("zip".equalsIgnoreCase(extension(archive.name))) {
                    try (ZipFile zip = new ZipFile(archive.documentId)) {
                        ZipEntry zipEntry = zip.getEntry(member.path);
                        if (zipEntry == null || zipEntry.isDirectory()) {
                            throw new IOException("Archive member is no longer available");
                        }
                        try (InputStream input = zip.getInputStream(zipEntry);
                             OutputStream stream = new FileOutputStream(output)) {
                            byte[] buffer = new byte[64 * 1024];
                            int count;
                            while ((count = input.read(buffer)) != -1) {
                                stream.write(buffer, 0, count);
                            }
                        }
                    }
                } else {
                    if (output.exists()) {
                        deleteRecursively(output);
                    }
                    NativeArchive.extractMember(
                        archive.documentId, root.getAbsolutePath(), member.path
                    );
                }
                runOnUiThread(() -> {
                    Entry preview = new Entry(
                        output.getAbsolutePath(),
                        output.getName(),
                        mimeType(output),
                        output.length(),
                        output.lastModified()
                    );
                    if (isTextEntry(preview, preview.mimeType)
                        || isPdfEntry(preview) || isImageEntry(preview)
                        || isOfficeDocumentEntry(preview)) {
                        previewEntry(preview);
                    } else {
                        openFile(preview);
                    }
                });
            } catch (IOException exception) {
                runOnUiThread(() ->
                    showError("Could not open this archive item", exception));
            } catch (UnsatisfiedLinkError error) {
                IOException exception = new IOException(
                    "Native archive engine is unavailable", error
                );
                runOnUiThread(() ->
                    showError("Could not open this archive item", exception));
            }
        });
    }

    private void extractZipArchive(Entry entry, String destinationPath) {
        if (destinationPath.trim().isEmpty()) {
            showError("Choose an extraction destination", new IllegalArgumentException());
            return;
        }
        if (archiveExtractionInProgress) {
            Toast.makeText(this, "An archive extraction is already running.",
                Toast.LENGTH_SHORT).show();
            return;
        }
        archiveExtractionInProgress = true;
        File destination = new File(destinationPath.trim());
        status.setText("Extracting " + entry.name + "...");
        fileExecutor.execute(() -> {
            try {
                List<String> conflicts = findZipConflicts(
                    new File(entry.documentId), destination
                );
                runOnUiThread(() -> {
                    if (conflicts.isEmpty()) {
                        startZipExtraction(entry, destination, CollisionChoice.KEEP_BOTH);
                    } else {
                        String shown = String.join("\n", conflicts);
                        AlertDialog dialog = createMenuDialog(
                            "Some files already exist",
                            shown,
                            new String[] {
                                "Keep both", "Replace existing", "Skip existing", "Cancel"
                            },
                            -1,
                            choice -> {
                                if (choice < 3) {
                                    startZipExtraction(entry, destination,
                                        CollisionChoice.values()[choice]);
                                } else {
                                    archiveExtractionInProgress = false;
                                }
                            });
                        dialog.setOnCancelListener(ignored ->
                            archiveExtractionInProgress = false);
                        dialog.show();
                    }
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    archiveExtractionInProgress = false;
                    showError("Could not inspect this archive", exception);
                });
            }
        });
    }

    private List<String> findZipConflicts(File archive, File destination) throws IOException {
        String destinationPath = destination.getCanonicalPath();
        String destinationPrefix = destinationPath + File.separator;
        List<String> conflicts = new ArrayList<>();
        try (ZipFile zip = new ZipFile(archive)) {
            Enumeration<? extends ZipEntry> zipEntries = zip.entries();
            while (zipEntries.hasMoreElements() && conflicts.size() < 5) {
                ZipEntry entry = zipEntries.nextElement();
                File output = new File(destination, entry.getName());
                String outputPath = output.getCanonicalPath();
                if (!outputPath.equals(destinationPath)
                    && !outputPath.startsWith(destinationPrefix)) {
                    throw new IOException("Archive contains an unsafe path");
                }
                if (output.exists() && (!entry.isDirectory() || !output.isDirectory())) {
                    conflicts.add(entry.getName());
                }
            }
        }
        return conflicts;
    }

    private void startZipExtraction(
        Entry entry,
        File destination,
        CollisionChoice collisionChoice
    ) {
        AtomicBoolean cancelled = new AtomicBoolean();
        archiveCancelled = cancelled;
        showExtractionProgress(entry);
        fileExecutor.execute(() -> {
            long[] lastUiUpdate = { 0 };
            try {
                extractZip(new File(entry.documentId), destination, cancelled,
                    collisionChoice, (done, total, name) -> {
                        long now = android.os.SystemClock.elapsedRealtime();
                        if (now - lastUiUpdate[0] < 150 && done < total) {
                            return;
                        }
                        lastUiUpdate[0] = now;
                        int percent = total <= 0 ? 0
                            : (int) Math.min(100, done * 100.0 / total);
                        runOnUiThread(() -> {
                            if (archiveCancelled == cancelled
                                && archiveProgressDialog != null
                                && archiveProgressDialog.isShowing()) {
                                archiveProgressBar.setIndeterminate(false);
                                archiveProgressLabel.setText("Extracting " + name
                                    + " - " + percent + "%");
                                archiveProgressBar.setProgress(percent);
                            }
                        });
                    });
                runOnUiThread(() -> {
                    archiveExtractionInProgress = false;
                    if (archiveCancelled == cancelled) {
                        archiveCancelled = null;
                    }
                    dismissExtractionProgress();
                    status.setText("Extracted to " + destination.getAbsolutePath());
                    Toast.makeText(this, "Archive extracted", Toast.LENGTH_SHORT).show();
                    if ("storage".equals(currentPage)) {
                        refresh();
                    }
                });
            } catch (IOException exception) {
                runOnUiThread(() -> {
                    archiveExtractionInProgress = false;
                    boolean wasCancelled = cancelled.get();
                    if (archiveCancelled == cancelled) {
                        archiveCancelled = null;
                    }
                    dismissExtractionProgress();
                    if (wasCancelled) {
                        Toast.makeText(this,
                            "Extraction cancelled; completed files may remain.",
                            Toast.LENGTH_LONG).show();
                    } else {
                        showError(
                            "Could not extract this archive; earlier files may remain",
                            exception
                        );
                    }
                });
            }
        });
    }

    private void showExtractionProgress(Entry entry) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(12), dp(18), dp(12));

        archiveProgressLabel = makeText("Preparing extraction...", 13, R.color.primary_text);
        archiveProgressLabel.setMaxLines(2);
        archiveProgressLabel.setEllipsize(android.text.TextUtils.TruncateAt.END);
        content.addView(archiveProgressLabel);

        archiveProgressBar = new ProgressBar(
            this, null, android.R.attr.progressBarStyleHorizontal
        );
        archiveProgressBar.setMax(100);
        archiveProgressBar.setIndeterminate(true);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(8)
        );
        progressParams.setMargins(0, dp(14), 0, dp(12));
        content.addView(archiveProgressBar, progressParams);

        archiveCancelButton = new Button(this);
        archiveCancelButton.setText("Cancel extraction");
        styleButton(archiveCancelButton);
        archiveCancelButton.setOnClickListener(view -> {
            if (archiveCancelled != null) {
                archiveCancelled.set(true);
                archiveProgressLabel.setText("Cancelling extraction...");
                archiveCancelButton.setEnabled(false);
            }
        });
        content.addView(archiveCancelButton, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(44)
        ));

        archiveProgressDialog = dialogBuilder()
            .setTitle("Extracting " + entry.name)
            .setView(content)
            .setCancelable(false)
            .create();
        archiveProgressDialog.show();
    }

    private void dismissExtractionProgress() {
        if (archiveProgressDialog != null) {
            archiveProgressDialog.dismiss();
            archiveProgressDialog = null;
        }
        archiveProgressBar = null;
        archiveProgressLabel = null;
        archiveCancelButton = null;
    }

    private List<String> extractZip(
        File archive,
        File destination,
        AtomicBoolean cancelled,
        CollisionChoice collisionChoice,
        ArchiveProgress progress
    ) throws IOException {
        String destinationPath = destination.getCanonicalPath();
        if (!destination.exists() && !destination.mkdirs()) {
            throw new IOException("Could not create " + destinationPath);
        }
        if (!destination.isDirectory()) {
            throw new IOException("Extraction destination is not a folder");
        }
        String destinationPrefix = destinationPath + File.separator;
        List<String> extracted = new ArrayList<>();
        try (ZipFile zip = new ZipFile(archive)) {
            long totalBytes = 0;
            Enumeration<? extends ZipEntry> sizeEntries = zip.entries();
            while (sizeEntries.hasMoreElements()) {
                long size = sizeEntries.nextElement().getSize();
                if (size > 0) {
                    totalBytes = totalBytes > Long.MAX_VALUE - size
                        ? Long.MAX_VALUE : totalBytes + size;
                }
            }
            long completedBytes = 0;
            Enumeration<? extends ZipEntry> zipEntries = zip.entries();
            while (zipEntries.hasMoreElements()) {
                if (cancelled.get()) {
                    throw new IOException("Extraction cancelled");
                }
                ZipEntry zipEntry = zipEntries.nextElement();
                File output = new File(destination, zipEntry.getName());
                String outputPath = output.getCanonicalPath();
                if (!outputPath.equals(destinationPath)
                    && !outputPath.startsWith(destinationPrefix)) {
                    throw new IOException("Archive contains an unsafe path");
                }
                if (zipEntry.isDirectory()) {
                    if (output.exists() && !output.isDirectory()) {
                        if (collisionChoice == CollisionChoice.SKIP) {
                            continue;
                        }
                        if (collisionChoice == CollisionChoice.REPLACE) {
                            deleteRecursively(output);
                        } else {
                            output = uniqueSibling(output);
                            outputPath = output.getCanonicalPath();
                        }
                    }
                    if (!output.isDirectory() && !output.mkdirs()) {
                        throw new IOException("Could not create " + outputPath);
                    }
                    continue;
                }
                File parent = output.getParentFile();
                if (parent == null || (!parent.isDirectory() && !parent.mkdirs())) {
                    throw new IOException("Could not create an extraction folder");
                }
                if (output.exists()) {
                    if (collisionChoice == CollisionChoice.SKIP) {
                        continue;
                    }
                    if (collisionChoice == CollisionChoice.REPLACE) {
                        deleteRecursively(output);
                    } else {
                        output = uniqueSibling(output);
                    }
                }
                try {
                    try (InputStream input = zip.getInputStream(zipEntry);
                         OutputStream stream = new FileOutputStream(output)) {
                        byte[] buffer = new byte[64 * 1024];
                        int count;
                        while ((count = input.read(buffer)) != -1) {
                            if (cancelled.get()) {
                                throw new IOException("Extraction cancelled");
                            }
                            stream.write(buffer, 0, count);
                            completedBytes += count;
                            progress.onProgress(completedBytes, totalBytes, zipEntry.getName());
                        }
                    }
                    extracted.add(output.getAbsolutePath());
                } catch (IOException exception) {
                    if (output.exists()) {
                        output.delete();
                    }
                    throw exception;
                }
            }
        }
        return extracted;
    }

    private File uniqueSibling(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        String stem = dot > 0 ? name.substring(0, dot) : name;
        String suffix = dot > 0 ? name.substring(dot) : "";
        File parent = file.getParentFile();
        int index = 1;
        File candidate;
        do {
            candidate = new File(parent, stem + " (" + index++ + ")" + suffix);
        } while (candidate.exists());
        return candidate;
    }

    private void addAction(LinearLayout row, String label, Runnable action) {
        addAction(row, 0, label, action, false);
    }

    private void addAction(
        LinearLayout row, int iconResource, String label, Runnable action, boolean weighted
    ) {
        Button button = new Button(this);
        button.setText(label);
        button.setSingleLine(true);
        button.setTextSize(iconResource == 0 ? 13 : 11);
        button.setMinWidth(weighted ? 0 : dp(76));
        styleButton(button, dp(weighted ? 12 : 20), dp(weighted ? 38 : 42));
        if (iconResource != 0) {
            android.graphics.drawable.Drawable icon =
                getDrawable(iconResource).mutate();
            icon.setColorFilter(getColor(R.color.primary_text),
                android.graphics.PorterDuff.Mode.SRC_IN);
            int iconSize = dp(weighted ? 16 : 20);
            icon.setBounds(0, 0, iconSize, iconSize);
            button.setCompoundDrawablesRelative(icon, null, null, null);
            button.setCompoundDrawablePadding(dp(4));
            button.setPadding(dp(4), 0, dp(4), 0);
        }
        button.setOnClickListener(view -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            weighted ? 0 : ViewGroup.LayoutParams.WRAP_CONTENT,
            dp(weighted ? 42 : 46),
            weighted ? 1 : 0
        );
        params.setMargins(0, 0, dp(weighted ? 4 : 6), 0);
        row.addView(button, params);
    }

    private HorizontalScrollView actionScroll(LinearLayout actions) {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(actions, new HorizontalScrollView.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        return scroll;
    }

    private LinearLayout.LayoutParams actionScrollParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(50)
        );
        params.setMargins(0, dp(3), 0, dp(3));
        return params;
    }

    private void styleButton(Button button) {
        styleButton(button, dp(20), dp(42));
    }

    private void styleButton(Button button, int cornerRadius, int minHeight) {
        button.setAllCaps(false);
        button.setTextColor(getColor(R.color.primary_text));
        GradientDrawable background = roundedBackground(
            getColor(R.color.card_background), cornerRadius
        );
        background.setStroke(dp(1), getColor(R.color.glass_border));
        button.setBackground(new RippleDrawable(
            ColorStateList.valueOf(getColor(R.color.rusty_orange_light)),
            background,
            null
        ));
        button.setPadding(dp(10), 0, dp(10), 0);
        button.setMinHeight(minHeight);
    }

    private AlertDialog.Builder dialogBuilder() {
        return new AlertDialog.Builder(
            new ContextThemeWrapper(this, R.style.RustyFilesDialogTheme)
        ) {
            @Override
            public AlertDialog create() {
                AlertDialog dialog = super.create();
                applyGlassPopup(dialog);
                return dialog;
            }
        };
    }

    private void applyGlassPopup(AlertDialog dialog) {
        android.view.Window window = dialog.getWindow();
        if (window == null) {
            throw new IllegalStateException("App popup has no window");
        }
        window.setBackgroundDrawable(getDrawable(R.drawable.glass_panel).mutate());
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.dimAmount = 0.35f;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            attributes.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
        }
        window.setAttributes(attributes);
        dialog.setOnShowListener(ignored -> {
            ListView menuList = dialog.getListView();
            if (menuList != null) {
                menuList.setDivider(null);
                menuList.setDividerHeight(0);
                menuList.setSelector(new RippleDrawable(
                    ColorStateList.valueOf(getColor(R.color.rusty_orange_light)),
                    null,
                    roundedFill(Color.WHITE, dp(16))
                ));
                menuList.setPadding(dp(6), 0, dp(6), 0);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                android.view.View decor = window.getDecorView();
                if (decor != null) {
                    decor.post(() -> {
                        if (dialog.isShowing() && window.getDecorView() != null) {
                            window.setBackgroundBlurRadius(dp(40));
                        }
                    });
                }
            }
        });
    }

    private void applyHyperGlass() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return;
        }
        WindowManager.LayoutParams attributes = getWindow().getAttributes();
        attributes.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
        getWindow().setAttributes(attributes);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        getWindow().setBackgroundBlurRadius(dp(32));
    }

    private BrowserTab activeTab() {
        return tabs.get(activeTab);
    }

    private void navigateToInternalRoot() {
        if (!hasStorageAccess() || tabs.isEmpty()) {
            requestStorageAccess();
            return;
        }
        File root = Environment.getExternalStorageDirectory();
        BrowserTab tab = activeTab();
        globalSearchActive = false;
        tab.folder = new Folder(root.getAbsolutePath(), "Internal storage");
        tab.parents.clear();
        selectedDocumentIds.clear();
        searchField.setText("");
        refresh();
    }

    private boolean isAtInternalStorageRoot(Folder folder) {
        return new File(folder.path).getAbsolutePath().equals(
            Environment.getExternalStorageDirectory().getAbsolutePath()
        );
    }

    private void createTab() {
        if (!hasStorageAccess() || tabs.isEmpty()) {
            requestStorageAccess();
            return;
        }
        selectedDocumentIds.clear();
        Folder folder = activeTab().folder;
        tabs.add(new BrowserTab(new Folder(folder.path, folder.name)));
        activeTab = tabs.size() - 1;
        searchField.setText("");
        refresh();
    }

    private void closeTab(int index) {
        if (tabs.size() <= 1) {
            return;
        }
        selectedDocumentIds.clear();
        tabs.remove(index);
        if (activeTab > index) {
            activeTab--;
        } else if (activeTab >= tabs.size()) {
            activeTab = tabs.size() - 1;
        }
        searchField.setText("");
        refresh();
    }

    private void renderTabs() {
        tabStrip.removeAllViews();
        int screenWidthDp = Math.round(
            getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density
        );
        int availableCardWidthDp = screenWidthDp - 32 - 36 - 16;
        int cardWidthDp = tabs.size() == 1
            ? availableCardWidthDp : Math.max(136, availableCardWidthDp / 2);
        for (int i = 0; i < tabs.size(); i++) {
            final int tabIndex = i;
            BrowserTab tab = tabs.get(i);
            boolean selected = i == activeTab;
            LinearLayout tabView = new LinearLayout(this);
            tabView.setGravity(Gravity.CENTER_VERTICAL);
            tabView.setPadding(dp(8), 0, dp(6), 0);
            tabView.setBackground(storageTabBackground(selected));
            tabView.setSelected(selected);

            ImageView icon = new ImageView(this);
            icon.setImageResource(R.drawable.storage_drive_icon);
            icon.setColorFilter(Color.WHITE);
            tabView.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));

            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            details.setGravity(Gravity.CENTER_VERTICAL);
            details.setPadding(dp(7), 0, dp(4), 0);
            TextView title = makeText(tab.folder.name, 12, R.color.primary_text);
            title.setTextColor(Color.WHITE);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            title.setSingleLine(true);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            details.addView(title);

            File volume = new File(tab.folder.path);
            long total = volume.getTotalSpace();
            long free = volume.getUsableSpace();
            long used = Math.max(0, total - free);
            String capacity = total <= 0 ? "" : selected
                ? formatSize(used) + " / " + formatSize(total) + " used"
                : formatSize(free) + " available";
            TextView capacityLabel = makeText(capacity, 10, R.color.secondary_text);
            capacityLabel.setTextColor(Color.argb(220, 255, 255, 255));
            capacityLabel.setSingleLine(true);
            capacityLabel.setEllipsize(android.text.TextUtils.TruncateAt.END);
            details.addView(capacityLabel);
            tabView.addView(details, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1
            ));

            tabView.setContentDescription(tab.folder.name
                + (capacity.isEmpty() ? "" : ", " + capacity));

            TextView close = makeText("×", 18, R.color.primary_text);
            close.setTextColor(Color.WHITE);
            close.setGravity(Gravity.CENTER);
            close.setContentDescription("Close tab " + tab.folder.name);
            close.setVisibility(tabs.size() > 2 ? View.VISIBLE : View.GONE);
            close.setOnClickListener(view -> closeTab(tabIndex));
            tabView.addView(close, new LinearLayout.LayoutParams(dp(22), dp(30)));

            tabView.setOnClickListener(view -> {
                if (activeTab != tabIndex) {
                    activeTab = tabIndex;
                    selectedDocumentIds.clear();
                    searchField.setText("");
                    refresh();
                }
            });
            tabView.setOnLongClickListener(view -> {
                closeTab(tabIndex);
                return true;
            });
            LinearLayout.LayoutParams tabParams = new LinearLayout.LayoutParams(
                dp(cardWidthDp), dp(42)
            );
            tabParams.setMargins(dp(2), 0, dp(2), 0);
            tabStrip.addView(tabView, tabParams);
        }
        TextView add = makeText("+", 22, R.color.primary_text);
        add.setTextColor(Color.WHITE);
        add.setGravity(Gravity.CENTER);
        add.setContentDescription("New tab");
        add.setOnClickListener(view -> createTab());
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(
            dp(30), dp(42)
        );
        addParams.setMargins(dp(2), 0, dp(2), 0);
        tabStrip.addView(add, addParams);
    }

    private LinearLayout storagePopupContent(String title) {
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(6), dp(6), dp(6), dp(6));
        TextView heading = makeText(title, 12, R.color.secondary_text);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        heading.setPadding(dp(12), dp(8), dp(12), dp(10));
        rows.addView(heading);
        addPanelDivider(rows);
        return rows;
    }

    private PopupWindow createStoragePopup(LinearLayout content) {
        PopupWindow popup = new PopupWindow(
            content, dp(252), ViewGroup.LayoutParams.WRAP_CONTENT, true
        );
        GradientDrawable background = roundedFill(
            Color.argb(242, 18, 20, 26), dp(22)
        );
        background.setStroke(dp(1), Color.argb(140, 255, 255, 255));
        popup.setBackgroundDrawable(background);
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(14));
        return popup;
    }

    private void showStorageActionsPopup(View anchor) {
        LinearLayout rows = storagePopupContent("STORAGE ACTIONS");
        PopupWindow popup = createStoragePopup(rows);
        addStoragePopupAction(rows, popup, "New folder",
            R.drawable.action_new_folder_color, this::createFolder);
        addPanelDivider(rows);
        addStoragePopupAction(rows, popup, "Sort",
            R.drawable.action_sort_color, () -> showSortOptionsPopup(anchor));
        addPanelDivider(rows);
        addStoragePopupAction(rows, popup, "View",
            R.drawable.action_details_menu, () -> showViewOptionsPopup(anchor));
        addPanelDivider(rows);
        addStoragePopupAction(rows, popup, "Refresh",
            R.drawable.action_refresh_color, this::refresh);
        popup.showAsDropDown(anchor, 0, dp(6), Gravity.END);
    }

    private void addStoragePopupAction(
        LinearLayout rows, PopupWindow popup, String label, int icon, Runnable action
    ) {
        LinearLayout row = addPanelRow(rows, label, icon, false, null, false, false);
        row.setContentDescription(label);
        row.setOnClickListener(view -> {
            popup.dismiss();
            action.run();
        });
    }

    private void showSortOptionsPopup(View anchor) {
        SortMode[] modes = SortMode.values();
        String[] labels = new String[modes.length];
        for (int i = 0; i < modes.length; i++) {
            labels[i] = modes[i].label;
        }
        int selected = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i] == sortMode) {
                selected = i;
                break;
            }
        }
        showStorageOptionsPopup(anchor, "SORT BY", labels, selected, choice -> {
            sortMode = modes[choice];
            refresh();
        });
    }

    private void showViewOptionsPopup(View anchor) {
        ViewMode[] modes = { ViewMode.LIST, ViewMode.DETAILS, ViewMode.GRID };
        String[] labels = { "List", "Details", "Grid" };
        int selected = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i] == viewMode) {
                selected = i;
                break;
            }
        }
        showStorageOptionsPopup(anchor, "VIEW", labels, selected, choice -> {
            viewMode = modes[choice];
            refresh();
        });
    }

    private void showStorageOptionsPopup(
        View anchor, String title, String[] labels, int selectedIndex, IndexAction action
    ) {
        LinearLayout rows = storagePopupContent(title);
        PopupWindow popup = createStoragePopup(rows);
        for (int i = 0; i < labels.length; i++) {
            if (i > 0) {
                addPanelDivider(rows);
            }
            final int itemIndex = i;
            LinearLayout row = addPanelRow(
                rows, labels[i], menuDialogIconResource(title, labels[i]),
                i == selectedIndex, null, false, true
            );
            row.setOnClickListener(view -> {
                popup.dismiss();
                action.onSelect(itemIndex);
            });
        }
        popup.showAsDropDown(anchor, 0, dp(6), Gravity.END);
    }

    private void toggleFolderBookmark(File folder) {
        try {
            String path = folder.getCanonicalPath();
            Set<String> saved = new HashSet<>(getPreferences(MODE_PRIVATE)
                .getStringSet(BOOKMARKS, new LinkedHashSet<>()));
            boolean removed = !saved.add(path);
            if (removed) {
                saved.remove(path);
            }
            getPreferences(MODE_PRIVATE).edit().putStringSet(BOOKMARKS, saved).apply();
            Toast.makeText(this, removed ? "Bookmark removed" : "Folder bookmarked",
                Toast.LENGTH_SHORT).show();
        } catch (IOException exception) {
            showError("Could not save this bookmark", exception);
        }
    }

    private boolean isFolderBookmarked(File folder) throws IOException {
        return getPreferences(MODE_PRIVATE)
            .getStringSet(BOOKMARKS, new LinkedHashSet<>())
            .contains(folder.getCanonicalPath());
    }

    private boolean isFileBookmarked(File file) {
        return getPreferences(MODE_PRIVATE)
            .getStringSet(BOOKMARKED_FILES, new LinkedHashSet<>())
            .contains(file.getAbsolutePath());
    }

    private boolean toggleFileBookmark(File file) {
        String path = file.getAbsolutePath();
        Set<String> saved = new LinkedHashSet<>(getPreferences(MODE_PRIVATE)
            .getStringSet(BOOKMARKED_FILES, new LinkedHashSet<>()));
        boolean bookmarked = !saved.remove(path);
        if (bookmarked) {
            saved.add(path);
        }
        getPreferences(MODE_PRIVATE).edit()
            .putStringSet(BOOKMARKED_FILES, saved)
            .apply();
        Toast.makeText(this, bookmarked ? "File bookmarked" : "File bookmark removed",
            Toast.LENGTH_SHORT).show();
        return bookmarked;
    }

    private void removeBookmark(Entry entry) {
        String key = entry.isDirectory() ? BOOKMARKS : BOOKMARKED_FILES;
        Set<String> saved = new LinkedHashSet<>(getPreferences(MODE_PRIVATE)
            .getStringSet(key, new LinkedHashSet<>()));
        if (saved.remove(entry.documentId)) {
            getPreferences(MODE_PRIVATE).edit().putStringSet(key, saved).apply();
            Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show();
        }
        showPage(currentPage);
    }

    private void showMenuDialog(
        String title,
        String[] items,
        int selectedIndex,
        IndexAction action
    ) {
        createMenuDialog(title, null, items, selectedIndex, action).show();
    }

    private void showMenuDialog(
        String title,
        String[] items,
        int selectedIndex,
        IndexAction action,
        boolean plainIcons,
        boolean showIndicators
    ) {
        createMenuDialog(title, null, items, selectedIndex, action,
            0, plainIcons, showIndicators).show();
    }

    private AlertDialog createMenuDialog(
        String title,
        String message,
        String[] items,
        int selectedIndex,
        IndexAction action
    ) {
        return createMenuDialog(title, message, items, selectedIndex, action, 0, false, true);
    }

    private AlertDialog createMenuDialog(
        String title,
        String message,
        String[] items,
        int selectedIndex,
        IndexAction action,
        int iconResource
    ) {
        return createMenuDialog(
            title, message, items, selectedIndex, action, iconResource, false, true
        );
    }

    private AlertDialog createMenuDialog(
        String title,
        String message,
        String[] items,
        int selectedIndex,
        IndexAction action,
        int iconResource,
        boolean plainIcons,
        boolean showIndicators
    ) {
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(8), dp(4), dp(8), dp(4));
        if (message != null && !message.isEmpty()) {
            TextView detail = makeText(message, 13, R.color.secondary_text);
            detail.setPadding(dp(8), dp(10), dp(8), dp(12));
            rows.addView(detail);
        }
        List<LinearLayout> menuRows = new ArrayList<>();
        boolean plainIconRows = plainIcons
            || "Storage locations".equals(title)
            || "App background".equals(title)
            || "Background color".equals(title);
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                addPanelDivider(rows);
            }
            boolean selected = i == selectedIndex;
            int itemIcon = iconResource != 0 ? iconResource
                : menuDialogIconResource(title, items[i]);
            menuRows.add(addPanelRow(
                rows,
                items[i],
                itemIcon,
                selected,
                null,
                !plainIconRows,
                showIndicators
            ));
        }
        if (items.length == 0 && (message == null || message.isEmpty())) {
            TextView empty = makeText("No items available.", 13, R.color.secondary_text);
            empty.setPadding(dp(16), dp(18), dp(16), dp(18));
            rows.addView(empty);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(20));
            }
        });
        scroll.setClipToOutline(true);
        scroll.addView(rows);
        int maxHeight = (int) (getResources().getDisplayMetrics().heightPixels * 0.62f);
        int contentHeight = (items.length == 0 ? 56 : items.length * 65 + 8)
            + (message == null ? 0 : 72);
        int menuHeight = Math.min(dp(contentHeight), maxHeight);
        scroll.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, menuHeight
        ));
        AlertDialog dialog = dialogBuilder()
            .setTitle(title)
            .setView(scroll)
            .create();
        for (int i = 0; i < menuRows.size(); i++) {
            final int itemIndex = i;
            if (action != null) {
                menuRows.get(i).setOnClickListener(view -> {
                    dialog.dismiss();
                    action.onSelect(itemIndex);
                });
            }
        }
        return dialog;
    }

    private int menuDialogIconResource(String title, String label) {
        if ("View".equalsIgnoreCase(title)) {
            switch (label) {
                case "List":
                    return R.drawable.action_list;
                case "Details":
                    return R.drawable.action_details;
                case "Grid":
                    return R.drawable.action_grid;
                default:
                    return menuIconResource(label);
            }
        }
        if ("Sort by".equalsIgnoreCase(title)) {
            return R.drawable.action_sort_color;
        }
        if ("Storage locations".equals(title)) {
            return storageLocationIconResource(label);
        }
        if ("App background".equals(title)) {
            if ("HyperGlass (default)".equals(label)) {
                return R.drawable.icon_bg_hyperglass;
            }
            if ("Choose a color".equals(label)) {
                return R.drawable.icon_bg_choose_color;
            }
            if ("Choose an image".equals(label)) {
                return R.drawable.icon_location_pictures;
            }
        }
        if ("Background color".equals(title)) {
            return backgroundColorIconResource(label);
        }
        return menuIconResource(label);
    }

    private int backgroundColorIconResource(String label) {
        switch (label) {
            case "AMOLED black":
            case "Midnight blue":
                return R.drawable.icon_color_moon;
            case "Charcoal":
                return R.drawable.icon_color_charcoal;
            case "Deep purple":
                return R.drawable.icon_color_crystal;
            case "Forest green":
                return R.drawable.icon_color_forest;
            case "Burgundy":
                return R.drawable.icon_color_burgundy;
            case "Slate":
                return R.drawable.icon_color_slate;
            case "Warm gray":
                return R.drawable.icon_color_warm_gray;
            case "Soft light":
                return R.drawable.icon_color_lightbulb;
            default:
                return menuIconResource(label);
        }
    }

    private int menuIconResource(String label) {
        String normalized = label.toLowerCase(Locale.ROOT);
        if (normalized.equals("up")) {
            return R.drawable.action_folder_up;
        }
        if (normalized.equals("cancel")) {
            return R.drawable.action_cancel;
        }
        if (normalized.equals("use this folder")) {
            return R.drawable.action_use_folder;
        }
        if (normalized.equals("new folder")) {
            return R.drawable.action_new_folder_color;
        }
        if (normalized.contains("refresh")) {
            return R.drawable.action_refresh_color;
        }
        if (normalized.contains("sort")) {
            return R.drawable.action_sort_color;
        }
        if (normalized.equals("open folder")) {
            return R.drawable.action_folder_open;
        }
        if (normalized.contains("bookmark") && normalized.contains("folder")) {
            return R.drawable.action_folder_bookmark;
        }
        if (normalized.contains("copy path")) {
            return R.drawable.action_copy_path;
        }
        if (normalized.contains("copy to folder")) {
            return R.drawable.action_folder_copy;
        }
        if (normalized.contains("move to folder")) {
            return R.drawable.action_folder_move;
        }
        if (normalized.contains("compress") || normalized.contains("zip")) {
            return R.drawable.action_compress_zip;
        }
        if (normalized.equals("select")) {
            return R.drawable.action_select;
        }
        if (normalized.equals("details")) {
            return R.drawable.action_details_menu;
        }
        if (normalized.contains("rename") || normalized.contains("replace")) {
            return R.drawable.action_rename_menu;
        }
        if (normalized.contains("delete")) {
            return R.drawable.action_delete_menu;
        }
        if (normalized.contains("bookmark")) {
            return R.drawable.icon_bookmark;
        }
        if (normalized.contains("open") && normalized.contains("folder")) {
            return R.drawable.action_folder_open;
        }
        if (normalized.contains("folder")) {
            return R.drawable.folder_icon;
        }
        if (normalized.contains("share")) {
            return android.R.drawable.ic_menu_share;
        }
        if (normalized.contains("copy") || normalized.contains("keep")) {
            return android.R.drawable.ic_menu_save;
        }
        if (normalized.contains("move")) {
            return android.R.drawable.ic_menu_directions;
        }
        if (normalized.contains("extract") || normalized.contains("install")) {
            return android.R.drawable.ic_menu_upload;
        }
        if (normalized.contains("detail") || normalized.contains("package")) {
            return android.R.drawable.ic_menu_info_details;
        }
        if (normalized.contains("storage") || normalized.contains("location")) {
            return android.R.drawable.ic_menu_manage;
        }
        if (normalized.contains("skip")) {
            return android.R.drawable.ic_menu_close_clear_cancel;
        }
        return android.R.drawable.ic_menu_view;
    }

    private int creditIconResource(String label) {
        String normalized = label.toLowerCase(Locale.ROOT);
        if (normalized.contains("rustyfiles project")) {
            return R.drawable.icon_credit_project;
        }
        if (normalized.contains("developer")) {
            return R.drawable.icon_credit_developer;
        }
        if (normalized.equals("adesyaefull")) {
            return R.drawable.icon_credit_person;
        }
        if (normalized.contains("github")) {
            return R.drawable.icon_github_star;
        }
        if (normalized.contains("ko-fi")) {
            return R.drawable.icon_kofi;
        }
        if (normalized.contains("coffee")) {
            return R.drawable.icon_buy_coffee;
        }
        return menuIconResource(label);
    }

    private int storageLocationIconResource(String label) {
        String normalized = label.toLowerCase(Locale.ROOT);
        if (normalized.equals("internal storage")) {
            return R.drawable.icon_location_internal;
        }
        if (normalized.startsWith("internal storage")) {
            return R.drawable.icon_location_drive;
        }
        if (normalized.contains("download")) {
            return R.drawable.icon_location_downloads;
        }
        if (normalized.contains("document")) {
            return R.drawable.icon_location_documents;
        }
        if (normalized.contains("picture")) {
            return R.drawable.icon_location_pictures;
        }
        if (normalized.contains("movie")) {
            return R.drawable.icon_location_movies;
        }
        if (normalized.contains("music")) {
            return R.drawable.icon_location_music;
        }
        if ("f84d-1584".equals(normalized)) {
            return R.drawable.icon_location_otg;
        }
        return R.drawable.icon_location_sd;
    }

    private boolean hasIntrinsicIconColor(int iconResource) {
        return iconResource == R.drawable.icon_bookmark
            || iconResource == R.drawable.action_folder_up
            || iconResource == R.drawable.action_cancel
            || iconResource == R.drawable.action_use_folder
            || iconResource == R.drawable.action_folder_open
            || iconResource == R.drawable.action_folder_bookmark
            || iconResource == R.drawable.action_folder_copy
            || iconResource == R.drawable.action_folder_move
            || iconResource == R.drawable.action_copy_path
            || iconResource == R.drawable.action_compress_zip
            || iconResource == R.drawable.action_select
            || iconResource == R.drawable.action_details_menu
            || iconResource == R.drawable.action_rename_menu
            || iconResource == R.drawable.action_delete_menu
            || iconResource == R.drawable.action_new_folder_color
            || iconResource == R.drawable.action_sort_color
            || iconResource == R.drawable.action_refresh_color
            || iconResource == R.drawable.folder_icon
            || iconResource == R.drawable.icon_settings_access
            || iconResource == R.drawable.icon_bookmarked_file
            || iconResource == R.drawable.icon_settings_locations
            || iconResource == R.drawable.icon_settings_palette
            || iconResource == R.drawable.icon_settings_original_credit
            || iconResource == R.drawable.icon_settings_android_port
            || iconResource == R.drawable.icon_credit_project
            || iconResource == R.drawable.icon_credit_developer
            || iconResource == R.drawable.icon_credit_person
            || iconResource == R.drawable.icon_github_star
            || iconResource == R.drawable.icon_kofi
            || iconResource == R.drawable.icon_buy_coffee
            || iconResource == R.drawable.icon_location_internal
            || iconResource == R.drawable.icon_location_drive
            || iconResource == R.drawable.icon_location_downloads
            || iconResource == R.drawable.icon_location_documents
            || iconResource == R.drawable.icon_location_pictures
            || iconResource == R.drawable.icon_location_movies
            || iconResource == R.drawable.icon_location_music
            || iconResource == R.drawable.icon_location_sd
            || iconResource == R.drawable.icon_location_otg
            || iconResource == R.drawable.icon_bg_hyperglass
            || iconResource == R.drawable.icon_bg_choose_color
            || iconResource == R.drawable.icon_color_moon
            || iconResource == R.drawable.icon_color_charcoal
            || iconResource == R.drawable.icon_color_crystal
            || iconResource == R.drawable.icon_color_forest
            || iconResource == R.drawable.icon_color_burgundy
            || iconResource == R.drawable.icon_color_slate
            || iconResource == R.drawable.icon_color_warm_gray
            || iconResource == R.drawable.icon_color_lightbulb;
    }

    private LinearLayout buildBookmarksPage(boolean filesOnly) {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(10), dp(16), dp(16));
        String title = filesOnly ? "Bookmarked Files" : "Bookmarked Folders";
        LinearLayout header = createPageHeader(title);
        addHeaderIcon(header, android.R.drawable.ic_media_previous,
            "Back to Settings", () -> showPage("settings"));
        page.addView(header);

        List<Entry> bookmarks = new ArrayList<>();
        if (!filesOnly) {
            Set<String> savedFolders = getPreferences(MODE_PRIVATE)
                .getStringSet(BOOKMARKS, new LinkedHashSet<>());
            for (String path : savedFolders) {
                File folder = new File(path);
                bookmarks.add(new Entry(path, folder.getName(), DIRECTORY_MIME_TYPE,
                    0, folder.lastModified()));
            }
        }
        if (filesOnly) {
            Set<String> savedFiles = getPreferences(MODE_PRIVATE)
                .getStringSet(BOOKMARKED_FILES, new LinkedHashSet<>());
            for (String path : savedFiles) {
                File file = new File(path);
                bookmarks.add(new Entry(path, file.getName(), mimeType(file),
                    file.length(), file.lastModified()));
            }
        }
        bookmarks.sort((left, right) ->
            left.documentId.compareToIgnoreCase(right.documentId));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(6), dp(6), dp(6), dp(6));
        panel.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        if (bookmarks.isEmpty()) {
            TextView empty = makeText(
                filesOnly
                    ? "No bookmarked files yet. Bookmark a file from its actions."
                    : "No bookmarked folders yet. Bookmark a folder from its actions.",
                14, R.color.secondary_text
            );
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(20), dp(16), dp(20));
            panel.addView(empty);
        } else {
            for (int i = 0; i < bookmarks.size(); i++) {
                Entry entry = bookmarks.get(i);
                File file = new File(entry.documentId);
                LinearLayout row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(10), dp(8), dp(8), dp(8));

                ImageView icon = new ImageView(this);
                icon.setImageResource(entry.isDirectory()
                    ? R.drawable.folder_icon : fileIconResource(file.getName()));
                row.addView(icon, new LinearLayout.LayoutParams(dp(36), dp(36)));

                LinearLayout details = new LinearLayout(this);
                details.setOrientation(LinearLayout.VERTICAL);
                details.setPadding(dp(10), 0, dp(8), 0);
                TextView name = makeText(file.getName(), 14, R.color.primary_text);
                name.setSingleLine(true);
                name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                details.addView(name);
                TextView path = makeText(file.getParent(), 10, R.color.secondary_text);
                path.setSingleLine(true);
                path.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
                details.addView(path);
                details.addView(makeText(entry.isDirectory()
                    ? "Folder · " + formatDate(file.lastModified())
                    : formatSize(file.length()) + " · " + formatDate(file.lastModified()),
                    10, R.color.secondary_text));
                row.addView(details, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
                ));

                ImageView bookmarkButton = new ImageView(this);
                bookmarkButton.setImageResource(R.drawable.icon_bookmark);
                bookmarkButton.setContentDescription("Remove bookmark");
                bookmarkButton.setPadding(dp(9), dp(9), dp(9), dp(9));
                bookmarkButton.setBackground(roundedBackground(
                    getColor(R.color.glass_surface), dp(20)
                ));
                row.addView(bookmarkButton, new LinearLayout.LayoutParams(dp(40), dp(40)));
                bookmarkButton.setOnClickListener(view -> {
                    removeBookmark(entry);
                });

                row.setBackground(new android.graphics.drawable.RippleDrawable(
                    ColorStateList.valueOf(getColor(R.color.rusty_orange_light)),
                    new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT),
                    roundedBackground(Color.WHITE, dp(16))
                ));
                row.setOnClickListener(view -> {
                    if (!file.exists() || !file.canRead()) {
                        showError("This bookmarked item is unavailable",
                            new IOException(file.getPath()));
                        return;
                    }
                    if (entry.isDirectory()) {
                        if (tabs.isEmpty()) {
                            requestStorageAccess();
                            return;
                        }
                        showPage("storage");
                        BrowserTab tab = activeTab();
                        tab.parents.addLast(tab.folder);
                        tab.folder = new Folder(file.getAbsolutePath(), file.getName());
                        selectedDocumentIds.clear();
                        searchField.setText("");
                        refresh();
                    } else {
                        previewEntry(entry);
                    }
                });
                row.setOnLongClickListener(view -> {
                    showEntryActions(entry);
                    return true;
                });
                panel.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ));
                if (i + 1 < bookmarks.size()) {
                    addPanelDivider(panel);
                }
            }
        }
        scroll.addView(panel);
        page.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));
        return page;
    }

    private void showLocations() {
        if (!hasStorageAccess() || tabs.isEmpty()) {
            requestStorageAccess();
            return;
        }
        List<File> locations = new ArrayList<>();
        File primary = Environment.getExternalStorageDirectory();
        addLocation(locations, primary);
        addLocation(locations, new File(primary, Environment.DIRECTORY_DOWNLOADS));
        addLocation(locations, new File(primary, Environment.DIRECTORY_DOCUMENTS));
        addLocation(locations, new File(primary, Environment.DIRECTORY_PICTURES));
        addLocation(locations, new File(primary, Environment.DIRECTORY_MOVIES));
        addLocation(locations, new File(primary, Environment.DIRECTORY_MUSIC));
        File[] appDirectories = getExternalFilesDirs(null);
        if (appDirectories != null) {
            for (File appDirectory : appDirectories) {
                if (appDirectory == null) {
                    continue;
                }
                File volumeRoot = appDirectory;
                for (int level = 0; level < 4 && volumeRoot != null; level++) {
                    volumeRoot = volumeRoot.getParentFile();
                }
                if (volumeRoot != null && volumeRoot.isDirectory() && volumeRoot.canRead()) {
                    addLocation(locations, volumeRoot);
                }
            }
        }
        String[] labels = new String[locations.size()];
        for (int i = 0; i < locations.size(); i++) {
            File folder = locations.get(i);
            labels[i] = folder.equals(primary) ? "Internal storage"
                : folder.getName().isEmpty() ? folder.getAbsolutePath() : folder.getName();
        }
        createMenuDialog("Storage locations", null, labels, -1, choice -> {
                File folder = locations.get(choice);
                BrowserTab tab = activeTab();
                globalSearchActive = false;
                tab.parents.addLast(tab.folder);
                tab.folder = new Folder(folder.getAbsolutePath(), labels[choice]);
                selectedDocumentIds.clear();
                searchField.setText("");
                refresh();
            }, 0).show();
    }

    private void addLocation(List<File> locations, File folder) {
        if (!folder.isDirectory() || !folder.canRead()) {
            return;
        }
        try {
            String path = folder.getCanonicalPath();
            for (File existing : locations) {
                if (existing.getCanonicalPath().equals(path)) {
                    return;
                }
            }
            locations.add(folder);
        } catch (IOException exception) {
            status.setText("Could not resolve storage location: " + folder.getPath());
        }
    }

    private boolean hasStorageAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager();
        }
        return checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED
            && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void updateStorageAccess() {
        boolean storageAccessGranted = hasStorageAccess();
        boolean accessChanged = !storageAccessKnown
            || storageAccessGranted != lastStorageAccessGranted;
        storageAccessKnown = true;
        lastStorageAccessGranted = storageAccessGranted;
        if (!storageAccessGranted) {
            storageInitialized = false;
            directoryLoadGeneration++;
            visibleEntries.clear();
            entryAdapter.notifyDataSetChanged();
            entriesEmpty.setVisibility(View.GONE);
            status.setText("Grant access to manage files across shared storage.");
            if (!accessPromptShown) {
                accessPromptShown = true;
                dialogBuilder()
                    .setTitle("Storage access required")
                    .setMessage("RustyFiles needs Android's all-files access to browse and manage shared storage. You can grant or revoke it in Settings.")
                    .setNegativeButton("Not now", null)
                    .setPositiveButton("Continue", (dialog, choice) -> requestStorageAccess())
                    .show();
            }
            if (accessChanged && "home".equals(currentPage)) {
                showPage("home");
            }
            return;
        }

        if (!storageInitialized) {
            storageInitialized = true;
            if (tabs.isEmpty()) {
                File root = Environment.getExternalStorageDirectory();
                tabs.add(new BrowserTab(new Folder(root.getAbsolutePath(), "Internal storage")));
                List<File> otherVolumes = removableStorageRoots(root);
                for (int i = 0; i < otherVolumes.size(); i++) {
                    tabs.add(new BrowserTab(new Folder(
                        otherVolumes.get(i).getAbsolutePath(),
                        "Internal storage " + (i + 2)
                    )));
                }
                activeTab = 0;
            }
        }
        if ("storage".equals(currentPage)) {
            refresh();
        }
        if (accessChanged && "home".equals(currentPage)) {
            showPage("home");
        }
    }

    private void requestStorageAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException exception) {
                showError("Android storage settings are unavailable", exception);
            }
        } else {
            requestPermissions(new String[] {
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            }, REQUEST_STORAGE_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_STORAGE_PERMISSION) {
            updateStorageAccess();
        } else if (requestCode == REQUEST_AUDIO_NOTIFICATIONS
            && grantResults.length > 0
            && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            AudioPlaybackService.refreshNotification();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_VOICE_SEARCH) {
            if (resultCode == RESULT_OK && data != null) {
                ArrayList<String> spoken = data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );
                if (spoken != null && !spoken.isEmpty()) {
                    searchField.setText(spoken.get(0));
                }
            }
            return;
        }
        if (requestCode != REQUEST_BACKGROUND_IMAGE || resultCode != RESULT_OK) {
            return;
        }
        Uri uri = data == null ? null : data.getData();
        if (uri == null) {
            showError("No background image was selected",
                new IOException("The image picker returned no URI"));
            return;
        }
        int flags = data.getFlags();
        if ((flags & Intent.FLAG_GRANT_READ_URI_PERMISSION) == 0
            || (flags & Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) == 0) {
            showError("The selected image cannot be kept after closing the app",
                new SecurityException("The image picker did not grant persistent access"));
            return;
        }
        try {
            getContentResolver().takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch (SecurityException exception) {
            showError("Could not keep access to the selected background image", exception);
            return;
        }

        android.content.SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        String oldUri = preferences.getString(APP_BACKGROUND_IMAGE_URI, null);
        if (oldUri != null && !oldUri.equals(uri.toString())) {
            releaseSavedBackgroundImagePermission();
        }
        preferences.edit()
            .putString(APP_BACKGROUND_MODE, BACKGROUND_MODE_IMAGE)
            .putString(APP_BACKGROUND_IMAGE_URI, uri.toString())
            .apply();
        applySavedAppBackground();
        Toast.makeText(this, "Background image saved", Toast.LENGTH_SHORT).show();
    }

    private void refresh() {
        if (isFinishing() || isDestroyed() || !hasStorageAccess() || tabs.isEmpty()) {
            return;
        }

        BrowserTab tab = activeTab();
        String folderPath = tab.folder.path;
        String query = searchField.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (homeCategoryNavigation && !"all".equals(categoryFilter)) {
            searchAllSharedStorage(query, true);
            return;
        }
        if ((globalSearchActive || searchAllStorage) && !query.isEmpty()) {
            globalSearchActive = true;
            searchAllSharedStorage(query, false);
            return;
        }
        globalSearchActive = false;
        String requestedCategory = categoryFilter;
        SortMode requestedSortMode = sortMode;
        ViewMode requestedViewMode = viewMode;
        long requestId = ++directoryLoadGeneration;

        File currentDirectory = new File(folderPath);
        long totalSpace = currentDirectory.getTotalSpace();
        long freeSpace = currentDirectory.getUsableSpace();
        String locationText = folderPath;
        if (totalSpace > 0) {
            locationText += " · " + formatSize(Math.max(0, totalSpace - freeSpace))
                + " / " + formatSize(totalSpace) + " used";
        }
        location.setText(locationText);
        renderTabs();
        boolean groupedList = requestedViewMode != ViewMode.GRID;
        entriesContainer.setBackground(groupedList
            ? getDrawable(R.drawable.glass_panel).mutate() : null);
        entriesContainer.setClipToOutline(groupedList);
        entriesList.setVisibility(groupedList ? View.VISIBLE : View.GONE);
        entriesGrid.setVisibility(groupedList ? View.GONE : View.VISIBLE);
        entriesEmpty.setVisibility(View.GONE);
        visibleEntries.clear();
        entryAdapter.notifyDataSetChanged();
        status.setText("Loading files...");

        directoryExecutor.execute(() -> {
            if (requestId != directoryLoadGeneration) {
                return;
            }
            ArrayList<Entry> found = new ArrayList<>();
            try {
                File directory = new File(folderPath);
                File[] children = directory.listFiles();
                if (!directory.isDirectory() || children == null) {
                    throw new IOException("Folder is unreadable or no longer exists");
                }
                found.ensureCapacity(children.length);
                for (File child : children) {
                    if (requestId != directoryLoadGeneration) {
                        return;
                    }
                    boolean isDirectory = child.isDirectory();
                    Entry entry = new Entry(
                        child.getAbsolutePath(),
                        child.getName(),
                        isDirectory ? DIRECTORY_MIME_TYPE : mimeType(child),
                        isDirectory ? 0 : child.length(),
                        child.lastModified()
                    );
                    if ((query.isEmpty()
                            || entry.name.toLowerCase(Locale.ROOT).contains(query))
                        && matchesCategory(entry, requestedCategory)) {
                        found.add(entry);
                    }
                }
                if (requestId != directoryLoadGeneration) {
                    return;
                }
                found.sort((left, right) ->
                    compareEntries(left, right, requestedSortMode));
            } catch (IOException | SecurityException exception) {
                runOnUiThread(() -> {
                    if (requestId == directoryLoadGeneration && !isFinishing()) {
                        showError("Could not read this folder", exception);
                    }
                });
                return;
            }

            runOnUiThread(() -> {
                if (requestId != directoryLoadGeneration || isFinishing() || isDestroyed()) {
                    return;
                }
                visibleEntries.clear();
                visibleEntries.addAll(found);
                Set<String> visibleIds = new HashSet<>();
                for (Entry entry : found) {
                    visibleIds.add(entry.documentId);
                }
                selectedDocumentIds.retainAll(visibleIds);
                if (pendingSelectedPath != null) {
                    if (visibleIds.contains(pendingSelectedPath)) {
                        selectedDocumentIds.add(pendingSelectedPath);
                    }
                    pendingSelectedPath = null;
                }
                entryAdapter.notifyDataSetChanged();
                if (found.isEmpty()) {
                    entriesEmpty.setText(query.isEmpty()
                        ? "This folder is empty." : "No files match your search.");
                    entriesEmpty.setVisibility(View.VISIBLE);
                }
                status.setText(found.size() + (found.size() == 1 ? " item" : " items")
                    + " · " + requestedViewMode.label + " view");
                updateActionBars();
            });
        });
    }

    private void searchAllSharedStorage(String query, boolean includeAllMatches) {
        long requestId = ++directoryLoadGeneration;
        location.setText("Searching all shared storage");
        entriesContainer.setBackground(getDrawable(R.drawable.glass_panel).mutate());
        entriesContainer.setClipToOutline(true);
        entriesList.setVisibility(View.VISIBLE);
        entriesGrid.setVisibility(View.GONE);
        entriesEmpty.setVisibility(View.GONE);
        visibleEntries.clear();
        selectedDocumentIds.clear();
        entryAdapter.notifyDataSetChanged();
        status.setText("Searching all readable shared storage...");
        updateActionBars();

        File primary = Environment.getExternalStorageDirectory();
        List<File> roots = new ArrayList<>();
        roots.add(primary);
        roots.addAll(removableStorageRoots(primary));
        SortMode requestedSortMode = sortMode;
        String requestedCategory = categoryFilter;
        directoryExecutor.execute(() -> {
            ArrayDeque<File> pending = new ArrayDeque<>(roots);
            Set<String> visitedDirectories = new HashSet<>();
            ArrayList<Entry> found = new ArrayList<>();
            int[] counts = { 0, 0 };
            long totalMatches = 0;
            long lastProgressUpdate = 0;

            while (!pending.isEmpty()) {
                if (requestId != directoryLoadGeneration) {
                    return;
                }
                File directory = pending.removeLast();
                String canonicalPath;
                try {
                    canonicalPath = directory.getCanonicalPath();
                } catch (IOException | SecurityException exception) {
                    counts[1]++;
                    continue;
                }
                boolean isDirectory;
                try {
                    isDirectory = directory.isDirectory();
                } catch (SecurityException exception) {
                    counts[1]++;
                    continue;
                }
                if (!visitedDirectories.add(canonicalPath) || !isDirectory) {
                    continue;
                }
                File[] children;
                try {
                    children = directory.listFiles();
                } catch (SecurityException exception) {
                    children = null;
                }
                if (children == null) {
                    counts[1]++;
                    continue;
                }
                counts[0]++;
                for (File child : children) {
                    if (requestId != directoryLoadGeneration) {
                        return;
                    }
                    boolean childIsDirectory;
                    try {
                        childIsDirectory = child.isDirectory();
                    } catch (SecurityException exception) {
                        counts[1]++;
                        continue;
                    }
                    if (childIsDirectory) {
                        pending.addLast(child);
                    }
                    if (child.getName().toLowerCase(Locale.ROOT).contains(query)) {
                        Entry entry = new Entry(
                            child.getAbsolutePath(),
                            child.getName(),
                            childIsDirectory ? DIRECTORY_MIME_TYPE : mimeType(child),
                            childIsDirectory ? 0 : child.length(),
                            child.lastModified()
                        );
                        if (!matchesCategory(entry, requestedCategory)) {
                            continue;
                        }
                        totalMatches++;
                        if (includeAllMatches || found.size() < MAX_GLOBAL_SEARCH_RESULTS) {
                            found.add(entry);
                        }
                    }
                }
                long now = android.os.SystemClock.elapsedRealtime();
                if (now - lastProgressUpdate >= 300) {
                    lastProgressUpdate = now;
                    int foldersScanned = counts[0];
                    int inaccessible = counts[1];
                    long matches = totalMatches;
                    runOnUiThread(() -> {
                        if (requestId == directoryLoadGeneration && !isFinishing()) {
                            status.setText("Searching... " + foldersScanned + " folders · "
                                + matches + " matches"
                                + (inaccessible == 0 ? "" : " · " + inaccessible + " inaccessible"));
                        }
                    });
                }
            }
            found.sort((left, right) -> compareEntries(left, right, requestedSortMode));
            long matchCount = totalMatches;
            boolean truncated = !includeAllMatches
                && matchCount > MAX_GLOBAL_SEARCH_RESULTS;
            runOnUiThread(() -> {
                if (requestId != directoryLoadGeneration || isFinishing() || isDestroyed()) {
                    return;
                }
                visibleEntries.clear();
                visibleEntries.addAll(found);
                entryAdapter.notifyDataSetChanged();
                location.setText(includeAllMatches
                    ? categoryDisplayName(requestedCategory) + " · all shared storage"
                    : "Search results · all shared storage");
                if (found.isEmpty()) {
                    entriesEmpty.setText("No matching files were found in readable shared storage.");
                    entriesEmpty.setVisibility(View.VISIBLE);
                }
                status.setText(matchCount + " results"
                    + (truncated ? " · showing first "
                        + MAX_GLOBAL_SEARCH_RESULTS : "")
                    + " · " + counts[0] + " folders scanned"
                    + (counts[1] == 0 ? "" : " · " + counts[1] + " inaccessible"));
                updateActionBars();
            });
        });
    }

    private String mimeType(File file) {
        String extension = extension(file.getName()).toLowerCase(Locale.ROOT);
        String type = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(
            extension
        );
        if (type == null && IMAGE_EXTENSIONS.contains("|" + extension + "|")) {
            return "image/*";
        }
        if (type == null && VIDEO_EXTENSIONS.contains("|" + extension + "|")) {
            return "video/*";
        }
        return type == null ? "application/octet-stream" : type;
    }

    private View createEntryView(Entry entry, boolean grid, View convertView) {
        EntryRowHolder holder;
        if (convertView == null || !(convertView.getTag() instanceof EntryRowHolder)
            || ((EntryRowHolder) convertView.getTag()).grid != grid) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(grid
                ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            row.setGravity(grid ? Gravity.CENTER : Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(8), dp(12), dp(8));
            row.setMinimumHeight(grid ? dp(104) : dp(62));

            ImageView icon = new ImageView(this);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                dp(grid ? 38 : 32), dp(grid ? 38 : 32)
            );
            if (!grid) {
                iconParams.setMargins(0, 0, dp(12), 0);
            }
            row.addView(icon, iconParams);

            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            details.setGravity(grid ? Gravity.CENTER : Gravity.CENTER_VERTICAL);
            if (grid) {
                details.setPadding(0, dp(4), 0, 0);
            }
            TextView name = new TextView(this);
            name.setTextSize(14);
            name.setTextColor(getColor(R.color.primary_text));
            name.setMaxLines(grid ? 3 : 1);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            details.addView(name);

            TextView subtitle = new TextView(this);
            subtitle.setTextSize(11);
            subtitle.setTextColor(getColor(R.color.secondary_text));
            subtitle.setMaxLines(2);
            subtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
            details.addView(subtitle);
            row.addView(details, new LinearLayout.LayoutParams(
                grid ? ViewGroup.LayoutParams.MATCH_PARENT : 0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                grid ? 0 : 1
            ));

            holder = new EntryRowHolder(row, icon, name, subtitle, grid);
            row.setTag(holder);
        } else {
            holder = (EntryRowHolder) convertView.getTag();
        }

        holder.icon.setImageResource(entry.isDirectory()
            ? R.drawable.folder_icon : fileIconResource(entry.name));
        holder.name.setText(entry.name);
        holder.name.setContentDescription(
            (entry.isDirectory() ? "Folder: " : "File: ") + entry.name
        );
        holder.subtitle.setText(entry.isDirectory()
            ? "Folder · " + formatDate(entry.modified)
            : formatSize(entry.size) + " · " + formatDate(entry.modified));

        if (selectedDocumentIds.contains(entry.documentId)) {
            holder.row.setBackground(navigationSelectionBackground());
        } else if (grid) {
            holder.row.setBackground(roundedBackground(
                getColor(R.color.card_background), dp(18)
            ));
        } else {
            holder.row.setBackground(new RippleDrawable(
                ColorStateList.valueOf(getColor(R.color.rusty_orange_light)),
                new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT),
                roundedBackground(Color.WHITE, dp(16))
            ));
        }

        holder.row.setOnClickListener(view -> {
            if (!selectedDocumentIds.isEmpty()) {
                toggleSelection(entry);
                return;
            }
            if (entry.isDirectory()) {
                globalSearchActive = false;
                selectedDocumentIds.clear();
                activeTab().parents.addLast(activeTab().folder);
                activeTab().folder = new Folder(entry.documentId, entry.name);
                searchField.setText("");
                refresh();
            } else {
                previewEntry(entry);
            }
        });
        holder.row.setOnLongClickListener(view -> {
            showEntryActions(entry);
            return true;
        });
        return holder.row;
    }

    private int compareEntries(Entry left, Entry right, SortMode requestedSortMode) {
        int directoryOrder = Boolean.compare(!left.isDirectory(), !right.isDirectory());
        if (directoryOrder != 0) {
            return directoryOrder;
        }
        switch (requestedSortMode) {
            case TYPE:
                int typeOrder = extension(left.name).compareToIgnoreCase(extension(right.name));
                return typeOrder != 0 ? typeOrder : left.name.compareToIgnoreCase(right.name);
            case NEWEST:
                return Long.compare(right.modified, left.modified);
            case OLDEST:
                return Long.compare(left.modified, right.modified);
            case LARGEST:
                return Long.compare(right.size, left.size);
            case NAME:
            default:
                return left.name.compareToIgnoreCase(right.name);
        }
    }

    private String extension(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1);
    }

    private String formatSize(long size) {
        if (size < 1024) {
            return size + " B";
        }
        String[] units = { "KB", "MB", "GB", "TB" };
        double value = size;
        int unit = -1;
        do {
            value /= 1024;
            unit++;
        } while (value >= 1024 && unit < units.length - 1);
        return String.format(Locale.ROOT, "%.1f %s", value, units[unit]);
    }

    private String formatDate(long time) {
        return time <= 0 ? "unknown" : android.text.format.DateFormat.getMediumDateFormat(this).format(time);
    }

    private void toggleSelection(Entry entry) {
        if (!selectedDocumentIds.add(entry.documentId)) {
            selectedDocumentIds.remove(entry.documentId);
        }
        entryAdapter.notifyDataSetChanged();
        updateActionBars();
    }

    private void updateActionBars() {
        selectionActions.setVisibility(
            selectedDocumentIds.isEmpty() ? View.GONE : View.VISIBLE
        );
        clipboardActions.setVisibility(clipboard.isEmpty() ? View.GONE : View.VISIBLE);
        boolean hasSelection = !selectedDocumentIds.isEmpty();
        boolean hasClipboard = !clipboard.isEmpty();
        if (floatingTransferControls != null) {
            floatingTransferControls.setVisibility(hasSelection || hasClipboard
                ? View.VISIBLE : View.GONE);
            floatingCopy.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
            floatingMove.setVisibility(hasSelection ? View.VISIBLE : View.GONE);
            floatingPaste.setVisibility(hasClipboard ? View.VISIBLE : View.GONE);
        }
    }

    private List<ClipboardEntry> selectedEntries() {
        List<ClipboardEntry> selected = new ArrayList<>();
        for (Entry entry : visibleEntries) {
            if (selectedDocumentIds.contains(entry.documentId)) {
                File parent = new File(entry.documentId).getParentFile();
                selected.add(new ClipboardEntry(
                    entry.documentId,
                    entry.name,
                    entry.mimeType,
                    parent == null ? activeTab().folder.path : parent.getAbsolutePath()
                ));
            }
        }
        return selected;
    }

    private void copySelection(boolean move) {
        List<ClipboardEntry> selected = selectedEntries();
        if (selected.isEmpty()) {
            return;
        }
        clipboard.clear();
        clipboard.addAll(selected);
        clipboardMove = move;
        status.setText((move ? "Ready to move " : "Copied ")
            + selected.size() + (selected.size() == 1 ? " item" : " items"));
        updateActionBars();
    }

    private void clearSelection() {
        selectedDocumentIds.clear();
        entryAdapter.notifyDataSetChanged();
        updateActionBars();
    }

    private void clearClipboard() {
        clipboard.clear();
        updateActionBars();
    }

    private void compressSelection() {
        List<Entry> selected = new ArrayList<>();
        for (Entry entry : visibleEntries) {
            if (selectedDocumentIds.contains(entry.documentId)) {
                selected.add(entry);
            }
        }
        compressEntries(selected);
    }

    private void compressEntries(List<Entry> sources) {
        if (sources.isEmpty() || tabs.isEmpty()) {
            return;
        }
        EditText name = nameInput(
            sources.size() == 1
                ? archiveStem(new File(sources.get(0).documentId)) + ".zip"
                : "Archive.zip"
        );
        dialogBuilder()
            .setTitle("Create ZIP archive")
            .setMessage("Selected files and folders will be compressed into a ZIP beside them.")
            .setView(name)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Create", (dialog, choice) -> {
                String requested = name.getText().toString().trim();
                if (requested.isEmpty()) {
                    showError("Enter an archive name", new IllegalArgumentException());
                    return;
                }
                if (!requested.toLowerCase(Locale.ROOT).endsWith(".zip")) {
                    requested += ".zip";
                }
                File parent = new File(activeTab().folder.path);
                File target;
                try {
                    target = childFile(parent, requested);
                } catch (IOException exception) {
                    showError("Invalid archive name", exception);
                    return;
                }
                if (target.exists()) {
                    target = uniqueSibling(target);
                }
                createZip(sources, target);
            })
            .show();
    }

    private void createZip(List<Entry> sources, File target) {
        File parent = target.getParentFile();
        if (parent == null || !parent.isDirectory() || !parent.canWrite()) {
            showError("The archive destination is not writable", new IOException(target.getPath()));
            return;
        }
        status.setText("Creating " + target.getName() + "...");
        fileExecutor.execute(() -> {
            File temporary = null;
            try {
                temporary = File.createTempFile(".rustyfiles-", ".zip", parent);
                try (ZipOutputStream zip = new ZipOutputStream(
                    new FileOutputStream(temporary))) {
                    for (Entry entry : sources) {
                        File source = new File(entry.documentId);
                        addZipPath(zip, source, source.getName());
                    }
                }
                if (target.exists()) {
                    throw new IOException("An item named " + target.getName() + " already exists");
                }
                Files.move(temporary.toPath(), target.toPath());
                runOnUiThread(() -> {
                    selectedDocumentIds.clear();
                    refresh();
                    Toast.makeText(this, "Created " + target.getName(),
                        Toast.LENGTH_SHORT).show();
                });
            } catch (Exception exception) {
                if (temporary != null && temporary.exists()) {
                    temporary.delete();
                }
                runOnUiThread(() -> showError("Could not create the ZIP archive", exception));
            }
        });
    }

    private void addZipPath(ZipOutputStream zip, File source, String entryName)
        throws IOException {
        if (Files.isSymbolicLink(source.toPath())) {
            throw new IOException("Symbolic links cannot be added to an archive");
        }
        if (source.isDirectory()) {
            String directoryEntry = entryName.endsWith("/") ? entryName : entryName + "/";
            zip.putNextEntry(new ZipEntry(directoryEntry));
            zip.closeEntry();
            File[] children = source.listFiles();
            if (children == null) {
                throw new IOException("Could not read " + source.getAbsolutePath());
            }
            java.util.Arrays.sort(children,
                (left, right) -> left.getName().compareToIgnoreCase(right.getName()));
            for (File child : children) {
                addZipPath(zip, child, directoryEntry + child.getName());
            }
            return;
        }
        if (!source.isFile() || !source.canRead()) {
            throw new IOException("Could not read " + source.getAbsolutePath());
        }
        zip.putNextEntry(new ZipEntry(entryName));
        try (InputStream input = new FileInputStream(source)) {
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = input.read(buffer)) != -1) {
                zip.write(buffer, 0, count);
            }
        } finally {
            zip.closeEntry();
        }
    }

    private void deleteSelection() {
        List<ClipboardEntry> selected = selectedEntries();
        if (selected.isEmpty()) {
            return;
        }
        dialogBuilder()
            .setTitle("Delete " + selected.size() + (selected.size() == 1 ? " item?" : " items?"))
            .setMessage("This removes the selected items from storage.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete", (dialog, choice) -> {
                status.setText("Deleting...");
                fileExecutor.execute(() -> {
                    try {
                        for (ClipboardEntry item : selected) {
                            deleteRecursively(new File(item.documentId));
                        }
                        runOnUiThread(() -> {
                            selectedDocumentIds.clear();
                            refresh();
                            Toast.makeText(this, "Deleted " + selected.size() + " items", Toast.LENGTH_SHORT).show();
                        });
                    } catch (Exception exception) {
                        runOnUiThread(() -> {
                            selectedDocumentIds.clear();
                            refresh();
                            showError("Some selected items may already have been deleted", exception);
                        });
                    }
                });
            })
            .show();
    }

    private void pasteClipboard() {
        if (clipboard.isEmpty() || tabs.isEmpty()) {
            return;
        }
        List<ClipboardEntry> items = new ArrayList<>(clipboard);
        boolean move = clipboardMove;
        BrowserTab tab = activeTab();
        File targetParent = new File(tab.folder.path);
        for (Folder ancestor : tab.parents) {
            if (items.stream().anyMatch(item ->
                DIRECTORY_MIME_TYPE.equals(item.mimeType)
                    && item.documentId.equals(ancestor.path))) {
                showError("A folder cannot be copied or moved inside itself", new IllegalArgumentException());
                return;
            }
        }
        if (move && items.stream().anyMatch(item -> item.sourceParentId.equals(targetParent.getPath()))) {
            status.setText("Choose a different folder to move these items");
            return;
        }
        try {
            for (ClipboardEntry item : items) {
                File source = new File(item.documentId);
                if (source.isDirectory() && isSameOrChild(targetParent, source)) {
                    showError(
                        "A folder cannot be copied or moved inside itself",
                        new IllegalArgumentException()
                    );
                    return;
                }
            }
        } catch (IOException exception) {
            showError("Could not validate the destination", exception);
            return;
        }
        status.setText((move ? "Moving " : "Copying ") + items.size() + " items...");
        fileExecutor.execute(() -> {
            try {
                for (ClipboardEntry item : items) {
                    File source = new File(item.documentId);
                    File destination = new File(targetParent, item.name);
                    if (destination.exists()) {
                        throw new IOException("An item named " + item.name + " already exists");
                    }
                    if (move) {
                        if (!source.renameTo(destination)) {
                            copyPath(source, destination);
                            deleteRecursively(source);
                        }
                    } else {
                        copyPath(source, destination);
                    }
                }
                runOnUiThread(() -> {
                    if (move) {
                        clipboard.clear();
                    }
                    selectedDocumentIds.clear();
                    refresh();
                    Toast.makeText(this, (move ? "Moved " : "Pasted ")
                        + items.size() + " items", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    selectedDocumentIds.clear();
                    refresh();
                    showError("Operation stopped; earlier items may already have changed", exception);
                });
            }
        });
    }

    private boolean isSameOrChild(File possibleChild, File parent) throws IOException {
        Path childPath = possibleChild.getCanonicalFile().toPath();
        Path parentPath = parent.getCanonicalFile().toPath();
        return childPath.equals(parentPath) || childPath.startsWith(parentPath);
    }

    private void copyPath(File source, File destination) throws IOException {
        if (Files.isSymbolicLink(source.toPath())) {
            throw new IOException("Copying symbolic links is not supported");
        }
        if (source.isDirectory()) {
            if (!destination.mkdir()) {
                throw new IOException("Could not create " + destination.getName());
            }
            File[] children = source.listFiles();
            if (children == null) {
                throw new IOException("Could not read " + source.getName());
            }
            try {
                for (File child : children) {
                    copyPath(child, new File(destination, child.getName()));
                }
            } catch (IOException exception) {
                deleteRecursively(destination);
                throw exception;
            }
            return;
        }
        if (!source.isFile() || !destination.createNewFile()) {
            throw new IOException("Could not create " + destination.getName());
        }
        try (InputStream input = new FileInputStream(source);
             OutputStream output = new FileOutputStream(destination)) {
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            output.flush();
        } catch (IOException exception) {
            destination.delete();
            throw exception;
        }
    }

    private void deleteRecursively(File file) throws IOException {
        if (!Files.isSymbolicLink(file.toPath()) && file.isDirectory()) {
            File[] children = file.listFiles();
            if (children == null) {
                throw new IOException("Could not read " + file.getName());
            }
            for (File child : children) {
                deleteRecursively(child);
            }
        }
        if (!file.delete()) {
            throw new IOException("Could not delete " + file.getAbsolutePath());
        }
    }

    private void openFile(Entry entry) {
        rememberRecent(new File(entry.documentId));
        if ("apk".equalsIgnoreCase(extension(entry.name))) {
            installApk(new File(entry.documentId));
            return;
        }
        Uri documentUri;
        try {
            documentUri = SharedFileProvider.uriForFile(this, new File(entry.documentId));
        } catch (IOException exception) {
            showError("Could not open this file", exception);
            return;
        }
        String mimeType = entry.mimeType == null
            || DIRECTORY_MIME_TYPE.equals(entry.mimeType)
            ? "*/*"
            : entry.mimeType;
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(documentUri, mimeType);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException exception) {
            showError("No app could open this file", exception);
        }
    }

    private void installApk(File apk) {
        if (!apk.isFile() || !apk.canRead()) {
            showError("This APK is not readable", new IOException(apk.getAbsolutePath()));
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            && !getPackageManager().canRequestPackageInstalls()) {
            pendingInstallPath = apk.getAbsolutePath();
            Intent settingsIntent = new Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + getPackageName())
            );
            try {
                startActivity(settingsIntent);
            } catch (ActivityNotFoundException exception) {
                pendingInstallPath = null;
                showError("Android's install-permission settings are unavailable", exception);
            }
            return;
        }
        try {
            Uri uri = SharedFileProvider.uriForFile(this, apk);
            Intent installer = new Intent(Intent.ACTION_VIEW);
            installer.setDataAndType(uri, "application/vnd.android.package-archive");
            installer.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(installer);
        } catch (ActivityNotFoundException | SecurityException | IOException exception) {
            showError("Android could not open the package installer", exception);
        }
    }

    private void openWith(Entry entry) {
        if (entry.isDirectory()) {
            openFile(entry);
            return;
        }
        try {
            Uri uri = SharedFileProvider.uriForFile(this, new File(entry.documentId));
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, entry.mimeType == null ? "*/*" : entry.mimeType);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Open with"));
        } catch (ActivityNotFoundException | SecurityException | IOException exception) {
            showError("No compatible app could open this file", exception);
        }
    }

    private void showApkInfo(Entry entry) {
        File apk = new File(entry.documentId);
        android.content.pm.PackageInfo info = getPackageManager().getPackageArchiveInfo(
            apk.getAbsolutePath(), PackageManager.GET_PERMISSIONS
        );
        if (info == null) {
            showError("This APK package could not be read", new IOException(apk.getAbsolutePath()));
            return;
        }
        android.content.pm.ApplicationInfo app = info.applicationInfo;
        String label = entry.name;
        if (app != null) {
            app.sourceDir = apk.getAbsolutePath();
            app.publicSourceDir = apk.getAbsolutePath();
            CharSequence packageLabel = getPackageManager().getApplicationLabel(app);
            if (packageLabel != null && packageLabel.length() > 0) {
                label = packageLabel.toString();
            }
        }
        String details = "Package: " + info.packageName
            + "\nVersion: " + (info.versionName == null ? "Unknown" : info.versionName)
            + "\nRequested permissions: "
            + (info.requestedPermissions == null ? 0 : info.requestedPermissions.length);
        dialogBuilder()
            .setTitle(label)
            .setMessage(details)
            .setNegativeButton("Close", null)
            .setPositiveButton("Install", (dialog, choice) -> installApk(apk))
            .show();
    }

    private void previewEntry(Entry entry) {
        if (entry.isDirectory()) {
            showEntryDetails(entry);
            return;
        }
        rememberRecent(new File(entry.documentId));
        if ("apk".equalsIgnoreCase(extension(entry.name))) {
            showApkInfo(entry);
            return;
        }
        if (isArchive(entry)) {
            showArchivePreview(entry);
            return;
        }
        if (isPdfEntry(entry)) {
            previewPdf(entry);
            return;
        }
        if (isImageEntry(entry)) {
            previewImage(entry);
            return;
        }
        if (isVideoEntry(entry)) {
            previewVideo(entry);
            return;
        }
        if (isAudioEntry(entry)) {
            previewAudio(entry);
            return;
        }
        if (isOfficeDocumentEntry(entry)) {
            previewOfficeDocument(entry);
            return;
        }
        String mimeType = entry.mimeType == null ? "" : entry.mimeType;
        if (isTextEntry(entry, mimeType)) {
            previewText(entry);
        } else {
            showEntryDetails(entry);
        }
    }

    private void previewAudio(Entry entry) {
        File selectedFile = new File(entry.documentId);
        if (!selectedFile.isFile() || !selectedFile.canRead()) {
            showError("This audio file cannot be read", new IOException(entry.documentId));
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[] { android.Manifest.permission.POST_NOTIFICATIONS },
                REQUEST_AUDIO_NOTIFICATIONS
            );
        }

        List<Entry> tracks = new ArrayList<>();
        for (Entry visible : visibleEntries) {
            if (!visible.isDirectory() && isAudioEntry(visible)) {
                tracks.add(visible);
            }
        }
        int selectedIndex = -1;
        for (int i = 0; i < tracks.size(); i++) {
            if (tracks.get(i).documentId.equals(entry.documentId)) {
                selectedIndex = i;
                break;
            }
        }
        if (selectedIndex < 0) {
            tracks.add(entry);
            selectedIndex = tracks.size() - 1;
        }

        int accent = Color.rgb(235, 25, 112);
        Handler handler = new Handler(Looper.getMainLooper());
        MediaPlayer[] player = { null };
        int[] trackIndex = { selectedIndex };
        int[] duration = { 0 };
        boolean[] prepared = { false };
        boolean[] seeking = { false };
        boolean[] repeat = { false };
        boolean[] shuffle = { false };
        float[] playbackSpeed = { 1f };
        Random random = new Random();

        LinearLayout fullPanel = new LinearLayout(this);
        fullPanel.setOrientation(LinearLayout.VERTICAL);
        fullPanel.setPadding(dp(18), 0, dp(18), dp(12));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView headerIcon = new ImageView(this);
        headerIcon.setImageResource(R.drawable.icon_audio_player);
        header.addView(headerIcon, new LinearLayout.LayoutParams(dp(28), dp(28)));
        TextView headerTitle = makeText("MP3 Player", 16, R.color.primary_text);
        headerTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams headerTitleParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        );
        headerTitleParams.setMargins(dp(10), 0, 0, 0);
        header.addView(headerTitle, headerTitleParams);
        ImageView close = new ImageView(this);
        close.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
        close.setColorFilter(getColor(R.color.secondary_text));
        close.setContentDescription("Close music player");
        close.setPadding(dp(8), dp(8), dp(8), dp(8));
        header.addView(close, new LinearLayout.LayoutParams(dp(40), dp(40)));
        fullPanel.addView(header);

        FrameLayout artwork = new FrameLayout(this);
        artwork.setBackground(roundedBackground(Color.rgb(23, 26, 32), dp(22)));
        artwork.setClipToOutline(true);
        ImageView albumCover = new ImageView(this);
        albumCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        artwork.addView(albumCover, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        View artworkShade = new View(this);
        artworkShade.setBackgroundColor(Color.argb(95, 0, 0, 0));
        artwork.addView(artworkShade, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        ImageView fallbackIcon = new ImageView(this);
        fallbackIcon.setImageResource(R.drawable.icon_audio_player);
        fallbackIcon.setPadding(dp(34), dp(34), dp(34), dp(34));
        artwork.addView(fallbackIcon, new FrameLayout.LayoutParams(
            dp(116), dp(116), Gravity.CENTER
        ));
        AudioWaveformView waveform = new AudioWaveformView(accent);
        FrameLayout.LayoutParams waveformParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(76), Gravity.BOTTOM
        );
        waveformParams.setMargins(dp(8), 0, dp(8), dp(10));
        artwork.addView(waveform, waveformParams);
        LinearLayout.LayoutParams artworkParams = new LinearLayout.LayoutParams(
            dp(220), dp(220)
        );
        artworkParams.gravity = Gravity.CENTER_HORIZONTAL;
        artworkParams.setMargins(0, dp(14), 0, dp(12));
        fullPanel.addView(artwork, artworkParams);

        TextView typeChip = makeText("", 11, R.color.primary_text);
        typeChip.setTextColor(accent);
        typeChip.setGravity(Gravity.CENTER);
        typeChip.setPadding(dp(12), dp(5), dp(12), dp(5));
        typeChip.setBackground(roundedBackground(Color.argb(36, 235, 25, 112), dp(16)));
        LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        chipParams.gravity = Gravity.CENTER_HORIZONTAL;
        fullPanel.addView(typeChip, chipParams);

        TextView trackName = makeText("", 15, R.color.primary_text);
        trackName.setTypeface(null, android.graphics.Typeface.BOLD);
        trackName.setGravity(Gravity.CENTER);
        trackName.setSingleLine(true);
        trackName.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        trackName.setPadding(0, dp(8), 0, 0);
        fullPanel.addView(trackName);
        TextView trackMetadata = makeText("", 11, R.color.secondary_text);
        trackMetadata.setGravity(Gravity.CENTER);
        trackMetadata.setSingleLine(true);
        trackMetadata.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams metadataParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        metadataParams.setMargins(0, dp(3), 0, dp(6));
        fullPanel.addView(trackMetadata, metadataParams);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(1);
        seekBar.setProgressTintList(ColorStateList.valueOf(accent));
        seekBar.setThumbTintList(ColorStateList.valueOf(accent));
        seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(0x55FFFFFF));
        fullPanel.addView(seekBar, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(34)
        ));
        LinearLayout timeRow = new LinearLayout(this);
        timeRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView positionLabel = makeText("00:00", 11, R.color.secondary_text);
        TextView durationLabel = makeText("00:00", 11, R.color.secondary_text);
        timeRow.addView(positionLabel, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        ));
        durationLabel.setGravity(Gravity.END);
        timeRow.addView(durationLabel);
        fullPanel.addView(timeRow);

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(0, dp(8), 0, dp(6));
        TextView shuffleButton = createAudioTextButton("⇄", "Shuffle off", 22);
        controls.addView(shuffleButton, new LinearLayout.LayoutParams(dp(48), dp(48)));
        ImageView previousButton = createAudioImageButton(
            android.R.drawable.ic_media_previous, "Previous track", 42, 8
        );
        controls.addView(previousButton, new LinearLayout.LayoutParams(dp(50), dp(50)));
        ImageView playButton = new ImageView(this);
        playButton.setImageResource(android.R.drawable.ic_media_play);
        playButton.setColorFilter(Color.WHITE);
        playButton.setPadding(dp(17), dp(17), dp(17), dp(17));
        playButton.setBackground(roundedBackground(accent, dp(32)));
        playButton.setContentDescription("Play");
        LinearLayout.LayoutParams playParams = new LinearLayout.LayoutParams(dp(62), dp(62));
        playParams.setMargins(dp(8), 0, dp(8), 0);
        controls.addView(playButton, playParams);
        ImageView nextButton = createAudioImageButton(
            android.R.drawable.ic_media_next, "Next track", 42, 8
        );
        controls.addView(nextButton, new LinearLayout.LayoutParams(dp(50), dp(50)));
        TextView repeatButton = createAudioTextButton("↻", "Repeat off", 22);
        controls.addView(repeatButton, new LinearLayout.LayoutParams(dp(48), dp(48)));
        fullPanel.addView(controls);

        LinearLayout options = new LinearLayout(this);
        options.setGravity(Gravity.CENTER_VERTICAL);
        TextView volumeIcon = makeText("◖))", 12, R.color.primary_text);
        volumeIcon.setGravity(Gravity.CENTER);
        volumeIcon.setPadding(dp(8), 0, 0, 0);
        options.addView(volumeIcon);
        SeekBar volume = new SeekBar(this);
        volume.setMax(100);
        volume.setProgress(85);
        volume.setProgressTintList(ColorStateList.valueOf(Color.WHITE));
        volume.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        volume.setProgressBackgroundTintList(ColorStateList.valueOf(0x55FFFFFF));
        options.addView(volume, new LinearLayout.LayoutParams(dp(100), dp(32)));
        TextView speedButton = createAudioTextButton("1.0x", "Playback speed", 12);
        speedButton.setPadding(dp(8), 0, dp(8), 0);
        speedButton.setBackground(roundedBackground(
            Color.argb(38, 255, 255, 255), dp(16)
        ));
        LinearLayout.LayoutParams speedParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)
        );
        speedParams.setMargins(dp(12), 0, dp(8), 0);
        options.addView(speedButton, speedParams);
        TextView encoding = makeText("", 10, R.color.secondary_text);
        encoding.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        options.addView(encoding, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        ));
        fullPanel.addView(options);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setPadding(dp(4), dp(8), dp(4), 0);
        TextView minimize = createAudioTextButton("MINIMIZE", "Minimize player", 12);
        minimize.setTextColor(getColor(R.color.secondary_text));
        footer.addView(minimize);
        View footerSpacer = new View(this);
        footer.addView(footerSpacer, new LinearLayout.LayoutParams(0, 1, 1));
        TextView closeFooter = createAudioTextButton("CLOSE", "Close player", 12);
        closeFooter.setTextColor(getColor(R.color.rusty_orange));
        footer.addView(closeFooter);
        fullPanel.addView(footer);

        LinearLayout miniPlayer = new LinearLayout(this);
        miniPlayer.setGravity(Gravity.CENTER_VERTICAL);
        miniPlayer.setPadding(dp(12), dp(8), dp(8), dp(8));
        miniPlayer.setVisibility(View.GONE);
        ImageView miniIcon = new ImageView(this);
        miniIcon.setImageResource(R.drawable.icon_audio_player);
        miniPlayer.addView(miniIcon, new LinearLayout.LayoutParams(dp(28), dp(28)));
        TextView miniName = makeText("", 13, R.color.primary_text);
        miniName.setSingleLine(true);
        miniName.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        LinearLayout.LayoutParams miniNameParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        );
        miniNameParams.setMargins(dp(10), 0, dp(8), 0);
        miniPlayer.addView(miniName, miniNameParams);
        ImageView miniPlay = createAudioImageButton(
            android.R.drawable.ic_media_pause, "Pause", 40, 8
        );
        miniPlayer.addView(miniPlay, new LinearLayout.LayoutParams(dp(42), dp(42)));
        ImageView miniClose = createAudioImageButton(
            android.R.drawable.ic_menu_close_clear_cancel, "Close player", 40, 10
        );
        miniPlayer.addView(miniClose, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(fullPanel);
        root.addView(miniPlayer);
        AlertDialog dialog = dialogBuilder()
            .setView(root)
            .create();
        Runnable[] updateProgress = new Runnable[1];
        java.util.function.IntConsumer[] startTrack = new java.util.function.IntConsumer[1];
        boolean[] explicitlyClosed = { false };
        Runnable refreshTrackLabels = () -> {
            Entry current = tracks.get(trackIndex[0]);
            String extension = extension(current.name).toLowerCase(Locale.ROOT);
            String type = current.mimeType != null && current.mimeType.startsWith("audio/")
                ? current.mimeType : "audio/" + (extension.isEmpty() ? "unknown" : extension);
            typeChip.setText("♫  " + type);
            trackName.setText(current.name);
            miniName.setText(current.name);
            trackMetadata.setText(formatSize(current.size) + " · " + type);
            encoding.setText(type);
            positionLabel.setText("00:00");
            durationLabel.setText("00:00");
            seekBar.setProgress(0);
            seekBar.setMax(1);
            waveform.setProgress(0f);
            albumCover.setImageDrawable(null);
            albumCover.setVisibility(View.GONE);
            fallbackIcon.setVisibility(View.VISIBLE);
            prepared[0] = false;
            playButton.setImageResource(android.R.drawable.ic_media_play);
            miniPlay.setImageResource(android.R.drawable.ic_media_play);
            playButton.setContentDescription("Play");
            miniPlay.setContentDescription("Play");
            duration[0] = 0;
        };
        updateProgress[0] = new Runnable() {
            @Override
            public void run() {
                MediaPlayer mediaPlayer = player[0];
                if (!dialog.isShowing() || mediaPlayer == null || !prepared[0]) {
                    return;
                }
                int currentDuration = mediaPlayer.getDuration();
                int position = mediaPlayer.getCurrentPosition();
                boolean playing = mediaPlayer.isPlaying();
                playButton.setImageResource(playing
                    ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
                miniPlay.setImageResource(playing
                    ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
                playButton.setContentDescription(playing ? "Pause" : "Play");
                miniPlay.setContentDescription(playing ? "Pause" : "Play");
                if (currentDuration > 0) {
                    duration[0] = currentDuration;
                    seekBar.setMax(currentDuration);
                    if (!seeking[0]) {
                        seekBar.setProgress(position);
                        positionLabel.setText(formatVideoTime(position));
                        waveform.setProgress((float) position / currentDuration);
                    }
                    durationLabel.setText(formatVideoTime(currentDuration));
                }
                handler.postDelayed(this, 400);
            }
        };
        startTrack[0] = index -> {
            if (index < 0 || index >= tracks.size() || !dialog.isShowing()) {
                return;
            }
            if (player[0] != null) {
                player[0].release();
                player[0] = null;
            }
            handler.removeCallbacks(updateProgress[0]);
            trackIndex[0] = index;
            Entry current = tracks.get(index);
            File audioFile = new File(current.documentId);
            if (!audioFile.isFile() || !audioFile.canRead()) {
                showError("This audio file cannot be read", new IOException(current.documentId));
                return;
            }
            refreshTrackLabels.run();
            MediaPlayer mediaPlayer = new MediaPlayer();
            player[0] = mediaPlayer;
            mediaPlayer.setAudioAttributes(new android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
            mediaPlayer.setOnPreparedListener(preparedPlayer -> {
                if (player[0] != preparedPlayer) {
                    return;
                }
                prepared[0] = true;
                duration[0] = preparedPlayer.getDuration();
                seekBar.setMax(Math.max(1, duration[0]));
                durationLabel.setText(formatVideoTime(duration[0]));
                preparedPlayer.setVolume(volume.getProgress() / 100f,
                    volume.getProgress() / 100f);
                preparedPlayer.start();
                AudioPlaybackService.attach(MainActivity.this, preparedPlayer, current.name);
                if (!dialog.isShowing()) {
                    preparedPlayer.setOnPreparedListener(null);
                    preparedPlayer.setOnCompletionListener(null);
                    preparedPlayer.setOnErrorListener(null);
                    return;
                }
                playButton.setImageResource(android.R.drawable.ic_media_pause);
                miniPlay.setImageResource(android.R.drawable.ic_media_pause);
                playButton.setContentDescription("Pause");
                miniPlay.setContentDescription("Pause");
                handler.post(updateProgress[0]);
            });
            mediaPlayer.setOnCompletionListener(completed -> {
                if (player[0] != completed) {
                    return;
                }
                if (repeat[0]) {
                    completed.seekTo(0);
                    completed.start();
                    return;
                }
                if (shuffle[0] && tracks.size() > 1) {
                    int next = trackIndex[0];
                    while (next == trackIndex[0]) {
                        next = random.nextInt(tracks.size());
                    }
                    startTrack[0].accept(next);
                } else if (trackIndex[0] + 1 < tracks.size()) {
                    startTrack[0].accept(trackIndex[0] + 1);
                } else {
                    completed.seekTo(completed.getDuration());
                    playButton.setImageResource(android.R.drawable.ic_media_play);
                    miniPlay.setImageResource(android.R.drawable.ic_media_play);
                    playButton.setContentDescription("Replay");
                    miniPlay.setContentDescription("Replay");
                }
            });
            mediaPlayer.setOnErrorListener((failed, what, extra) -> {
                prepared[0] = false;
                handler.removeCallbacks(updateProgress[0]);
                if (!dialog.isShowing()) {
                    AudioPlaybackService.stopPlayback(MainActivity.this, failed);
                    return true;
                }
                showError("Could not play " + current.name,
                    new IOException("MediaPlayer error " + what + ", " + extra));
                return true;
            });
            try {
                mediaPlayer.setDataSource(audioFile.getAbsolutePath());
                AudioPlaybackService.attach(this, mediaPlayer, current.name);
                mediaPlayer.prepareAsync();
            } catch (IOException | IllegalArgumentException | SecurityException
                     | IllegalStateException exception) {
                player[0] = null;
                mediaPlayer.release();
                showError("Could not start audio playback", exception);
                return;
            }

            fileExecutor.execute(() -> {
                MediaMetadataRetriever retriever = new MediaMetadataRetriever();
                Bitmap cover = null;
                String artist = null;
                String album = null;
                String bitrate = null;
                String sampleRate = null;
                try {
                    retriever.setDataSource(audioFile.getAbsolutePath());
                    artist = retriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_ARTIST);
                    album = retriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_ALBUM);
                    bitrate = retriever.extractMetadata(
                        MediaMetadataRetriever.METADATA_KEY_BITRATE);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        sampleRate = retriever.extractMetadata(
                            MediaMetadataRetriever.METADATA_KEY_SAMPLERATE);
                    }
                    byte[] picture = retriever.getEmbeddedPicture();
                    if (picture != null) {
                        cover = BitmapFactory.decodeByteArray(picture, 0, picture.length);
                    }
                } catch (IllegalArgumentException | IllegalStateException | SecurityException exception) {
                    android.util.Log.w("RustyFiles", "Could not read audio metadata", exception);
                } finally {
                    try {
                        retriever.release();
                    } catch (IOException exception) {
                        android.util.Log.w("RustyFiles", "Could not release audio metadata", exception);
                    }
                }
                Bitmap artworkBitmap = cover;
                String trackArtist = artist;
                String trackAlbum = album;
                String trackBitrate = bitrate;
                String trackSampleRate = sampleRate;
                runOnUiThread(() -> {
                    if (!dialog.isShowing() || trackIndex[0] != index) {
                        if (artworkBitmap != null) {
                            artworkBitmap.recycle();
                        }
                        return;
                    }
                    if (artworkBitmap != null && !artworkBitmap.isRecycled()) {
                        albumCover.setImageBitmap(artworkBitmap);
                        albumCover.setVisibility(View.VISIBLE);
                        fallbackIcon.setVisibility(View.GONE);
                    }
                    List<String> metadata = new ArrayList<>();
                    if (trackArtist != null && !trackArtist.trim().isEmpty()) {
                        metadata.add(trackArtist);
                    }
                    if (trackAlbum != null && !trackAlbum.trim().isEmpty()) {
                        metadata.add(trackAlbum);
                    }
                    metadata.add(formatSize(current.size));
                    if (trackBitrate != null) {
                        try {
                            metadata.add((Long.parseLong(trackBitrate) / 1000) + " kbps");
                        } catch (NumberFormatException ignored) {
                            metadata.add(trackBitrate);
                        }
                    }
                    trackMetadata.setText(android.text.TextUtils.join(" · ", metadata));
                    if (trackSampleRate != null) {
                        try {
                            encoding.setText(String.format(Locale.getDefault(), "%.1f kHz",
                                Integer.parseInt(trackSampleRate) / 1000f));
                        } catch (NumberFormatException ignored) {
                            encoding.setText(trackSampleRate + " Hz");
                        }
                    }
                });
            });
        };

        shuffleButton.setOnClickListener(view -> {
            shuffle[0] = !shuffle[0];
            shuffleButton.setTextColor(shuffle[0] ? accent : getColor(R.color.secondary_text));
            shuffleButton.setContentDescription(shuffle[0] ? "Shuffle on" : "Shuffle off");
        });
        repeatButton.setOnClickListener(view -> {
            repeat[0] = !repeat[0];
            repeatButton.setTextColor(repeat[0] ? accent : getColor(R.color.secondary_text));
            repeatButton.setContentDescription(repeat[0] ? "Repeat on" : "Repeat off");
        });
        previousButton.setOnClickListener(view -> {
            if (player[0] != null && prepared[0] && player[0].getCurrentPosition() > 3000) {
                player[0].seekTo(0);
            } else if (trackIndex[0] > 0) {
                startTrack[0].accept(trackIndex[0] - 1);
            }
        });
        nextButton.setOnClickListener(view -> {
            if (trackIndex[0] + 1 < tracks.size()) {
                startTrack[0].accept(trackIndex[0] + 1);
            }
        });
        playButton.setOnClickListener(view -> {
            MediaPlayer current = player[0];
            if (current == null || !prepared[0]) {
                return;
            }
            if (current.isPlaying()) {
                current.pause();
                AudioPlaybackService.updatePlaybackState(MainActivity.this, false);
                playButton.setImageResource(android.R.drawable.ic_media_play);
                miniPlay.setImageResource(android.R.drawable.ic_media_play);
                playButton.setContentDescription("Play");
                miniPlay.setContentDescription("Play");
            } else {
                if (current.getCurrentPosition() >= current.getDuration()) {
                    current.seekTo(0);
                }
                current.start();
                AudioPlaybackService.updatePlaybackState(MainActivity.this, true);
                playButton.setImageResource(android.R.drawable.ic_media_pause);
                miniPlay.setImageResource(android.R.drawable.ic_media_pause);
                playButton.setContentDescription("Pause");
                miniPlay.setContentDescription("Pause");
            }
        });
        miniPlay.setOnClickListener(view -> playButton.performClick());
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    positionLabel.setText(formatVideoTime(progress));
                    if (duration[0] > 0) {
                        waveform.setProgress((float) progress / duration[0]);
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                seeking[0] = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                seeking[0] = false;
                if (player[0] != null && prepared[0]) {
                    player[0].seekTo(bar.getProgress());
                }
            }
        });
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (player[0] != null) {
                    float level = progress / 100f;
                    player[0].setVolume(level, level);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {}

            @Override
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        speedButton.setOnClickListener(view -> {
            playbackSpeed[0] = playbackSpeed[0] >= 1.5f ? 0.75f : playbackSpeed[0] + 0.25f;
            speedButton.setText(String.format(Locale.getDefault(), "%.2gx", playbackSpeed[0]));
            if (player[0] != null && prepared[0]) {
                try {
                    player[0].setPlaybackParams(
                        player[0].getPlaybackParams().setSpeed(playbackSpeed[0])
                    );
                } catch (IllegalArgumentException | IllegalStateException exception) {
                    showError("Could not change playback speed", exception);
                }
            }
        });

        Runnable minimizePlayer = () -> {
            fullPanel.setVisibility(View.GONE);
            miniPlayer.setVisibility(View.VISIBLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setLayout(
                    Math.min(getResources().getDisplayMetrics().widthPixels - dp(32), dp(520)),
                    WindowManager.LayoutParams.WRAP_CONTENT
                );
            }
        };
        Runnable restorePlayer = () -> {
            miniPlayer.setVisibility(View.GONE);
            fullPanel.setVisibility(View.VISIBLE);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setLayout(
                    Math.min(getResources().getDisplayMetrics().widthPixels - dp(32), dp(520)),
                    WindowManager.LayoutParams.WRAP_CONTENT
                );
            }
        };
        minimize.setOnClickListener(view -> minimizePlayer.run());
        miniPlayer.setOnClickListener(view -> restorePlayer.run());
        Runnable closePlayer = () -> {
            explicitlyClosed[0] = true;
            dialog.dismiss();
        };
        miniClose.setOnClickListener(view -> closePlayer.run());
        close.setOnClickListener(view -> closePlayer.run());
        closeFooter.setOnClickListener(view -> closePlayer.run());
        dialog.setOnDismissListener(ignored -> {
            handler.removeCallbacks(updateProgress[0]);
            if (player[0] != null) {
                MediaPlayer dismissedPlayer = player[0];
                if (explicitlyClosed[0]) {
                    dismissedPlayer.setOnPreparedListener(null);
                    dismissedPlayer.setOnCompletionListener(null);
                    dismissedPlayer.setOnErrorListener(null);
                    AudioPlaybackService.stopPlayback(MainActivity.this, dismissedPlayer);
                    player[0] = null;
                    prepared[0] = false;
                } else if (prepared[0]) {
                    dismissedPlayer.setOnPreparedListener(null);
                    dismissedPlayer.setOnCompletionListener(null);
                    dismissedPlayer.setOnErrorListener(null);
                }
            }
        });
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                Math.min(getResources().getDisplayMetrics().widthPixels - dp(32), dp(520)),
                WindowManager.LayoutParams.WRAP_CONTENT
            );
        }
        startTrack[0].accept(selectedIndex);
    }

    private ImageView createAudioImageButton(
        int icon, String description, int size, int padding
    ) {
        ImageView button = new ImageView(this);
        button.setImageResource(icon);
        button.setColorFilter(getColor(R.color.primary_text));
        button.setContentDescription(description);
        button.setPadding(dp(padding), dp(padding), dp(padding), dp(padding));
        return button;
    }

    private TextView createAudioTextButton(String label, String description, int size) {
        TextView button = makeText(label, size, R.color.primary_text);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription(description);
        return button;
    }

    private boolean isImageEntry(Entry entry) {
        String mimeType = entry.mimeType == null ? "" : entry.mimeType;
        return mimeType.startsWith("image/")
            || IMAGE_EXTENSIONS.contains("|"
                + extension(entry.name).toLowerCase(Locale.ROOT) + "|");
    }

    private boolean isVideoEntry(Entry entry) {
        String mimeType = entry.mimeType == null ? "" : entry.mimeType;
        return mimeType.startsWith("video/")
            || VIDEO_EXTENSIONS.contains("|"
                + extension(entry.name).toLowerCase(Locale.ROOT) + "|");
    }

    private boolean isPdfEntry(Entry entry) {
        return "application/pdf".equals(entry.mimeType)
            || "pdf".equalsIgnoreCase(extension(entry.name));
    }

    private boolean isOfficeDocumentEntry(Entry entry) {
        return OFFICE_DOCUMENT_EXTENSIONS.contains("|"
            + extension(entry.name).toLowerCase(Locale.ROOT) + "|");
    }

    private void rememberRecent(File file) {
        Set<String> paths = new HashSet<>(getPreferences(MODE_PRIVATE)
            .getStringSet(RECENT_FILES, new LinkedHashSet<>()));
        paths.add(file.getAbsolutePath());
        while (paths.size() > 30) {
            String oldestPath = null;
            long oldestModified = Long.MAX_VALUE;
            for (String path : paths) {
                File candidate = new File(path);
                long modified = candidate.lastModified();
                if (oldestPath == null || modified < oldestModified) {
                    oldestPath = path;
                    oldestModified = modified;
                }
            }
            if (oldestPath == null) {
                break;
            }
            paths.remove(oldestPath);
        }
        getPreferences(MODE_PRIVATE).edit().putStringSet(RECENT_FILES, paths).apply();
    }

    private boolean isTextEntry(Entry entry, String mimeType) {
        if (mimeType != null && (mimeType.startsWith("text/")
            || "application/json".equals(mimeType)
            || "application/xml".equals(mimeType))) {
            return true;
        }
        String extension = extension(entry.name).toLowerCase(Locale.ROOT);
        return TEXT_EXTENSIONS.contains("|" + extension + "|");
    }

    private Uri documentUri(Entry entry) {
        return Uri.fromFile(new File(entry.documentId));
    }

    private void previewOfficeDocument(Entry entry) {
        fileExecutor.execute(() -> {
            try {
                String text = readOfficeDocumentText(new File(entry.documentId),
                    extension(entry.name).toLowerCase(Locale.ROOT));
                runOnUiThread(() -> showTextPreview(entry, text));
            } catch (IOException | XmlPullParserException exception) {
                runOnUiThread(() -> showError("Could not preview " + entry.name, exception));
            }
        });
    }

    private String readOfficeDocumentText(File file, String extension)
        throws IOException, XmlPullParserException {
        StringBuilder text = new StringBuilder();
        try (ZipFile archive = new ZipFile(file)) {
            List<ZipEntry> parts = new ArrayList<>();
            Enumeration<? extends ZipEntry> entries = archive.entries();
            while (entries.hasMoreElements()) {
                ZipEntry part = entries.nextElement();
                String name = part.getName();
                boolean supportedPart = ("docx".equals(extension)
                    && "word/document.xml".equals(name))
                    || (("odt".equals(extension) || "ods".equals(extension)
                        || "odp".equals(extension)) && "content.xml".equals(name))
                    || ("pptx".equals(extension) && name.startsWith("ppt/slides/slide")
                        && name.endsWith(".xml"))
                    || ("xlsx".equals(extension)
                        && ("xl/sharedStrings.xml".equals(name)
                            || (name.startsWith("xl/worksheets/sheet")
                                && name.endsWith(".xml"))));
                if (supportedPart && !part.isDirectory()) {
                    parts.add(part);
                }
            }
            parts.sort((left, right) -> left.getName().compareTo(right.getName()));
            if (parts.isEmpty()) {
                throw new IOException("This document contains no supported text content");
            }
            for (ZipEntry part : parts) {
                if (text.length() >= TEXT_PREVIEW_LIMIT_BYTES) {
                    break;
                }
                appendOfficeXmlText(archive, part, text);
                text.append('\n');
            }
        }
        if (text.length() == 0) {
            throw new IOException("No readable text was found in this document");
        }
        if (text.length() >= TEXT_PREVIEW_LIMIT_BYTES) {
            text.setLength(TEXT_PREVIEW_LIMIT_BYTES);
            text.append("\n\n[Preview limited to the first 4 MB]");
        }
        return text.toString().trim();
    }

    private void appendOfficeXmlText(ZipFile archive, ZipEntry part, StringBuilder text)
        throws IOException, XmlPullParserException {
        XmlPullParser parser = Xml.newPullParser();
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false);
        try (InputStream input = archive.getInputStream(part)) {
            parser.setInput(input, null);
            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT
                && text.length() < TEXT_PREVIEW_LIMIT_BYTES) {
                if (event == XmlPullParser.START_TAG) {
                    String tag = parser.getName();
                    if ("p".equals(tag) || "row".equals(tag) || "tr".equals(tag)) {
                        text.append('\n');
                    }
                } else if (event == XmlPullParser.TEXT) {
                    String value = parser.getText();
                    if (value != null && !value.trim().isEmpty()) {
                        int remaining = TEXT_PREVIEW_LIMIT_BYTES - text.length();
                        text.append(value, 0, Math.min(value.length(), remaining));
                        if (text.length() < TEXT_PREVIEW_LIMIT_BYTES) {
                            text.append(' ');
                        }
                    }
                }
                event = parser.next();
            }
        }
    }

    private void previewText(Entry entry) {
        Uri uri = documentUri(entry);
        fileExecutor.execute(() -> {
            try (InputStream input = getContentResolver().openInputStream(uri);
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                if (input == null) {
                    throw new IOException("The file could not be read");
                }
                byte[] buffer = new byte[8192];
                int total = 0;
                int count;
                while (total < TEXT_PREVIEW_LIMIT_BYTES && (count = input.read(
                    buffer, 0, Math.min(buffer.length, TEXT_PREVIEW_LIMIT_BYTES - total)
                )) != -1) {
                    output.write(buffer, 0, count);
                    total += count;
                }
                boolean truncated = input.read() != -1;
                String text = decodeText(output.toByteArray())
                    + (truncated ? "\n\n[Preview limited to the first 4 MB]" : "");
                runOnUiThread(() -> showTextPreview(entry, text, !truncated));
            } catch (Exception exception) {
                runOnUiThread(() -> showError("Could not preview " + entry.name, exception));
            }
        });
    }

    private String decodeText(byte[] bytes) {
        int offset = 0;
        java.nio.charset.Charset charset = StandardCharsets.UTF_8;
        if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF
            && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) {
            offset = 3;
        } else if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFF
            && (bytes[1] & 0xFF) == 0xFE) {
            offset = 2;
            charset = StandardCharsets.UTF_16LE;
        } else if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFE
            && (bytes[1] & 0xFF) == 0xFF) {
            offset = 2;
            charset = StandardCharsets.UTF_16BE;
        }
        return new String(bytes, offset, bytes.length - offset, charset);
    }

    private void showTextPreview(Entry entry, String text) {
        showTextPreview(entry, text, false);
    }

    private void showTextPreview(Entry entry, String text, boolean editable) {
        TextView content = new TextView(this);
        content.setText(text);
        content.setTextIsSelectable(true);
        content.setTextColor(getColor(R.color.primary_text));
        content.setTextSize(13);
        content.setTypeface(android.graphics.Typeface.MONOSPACE);
        content.setPadding(dp(16), dp(12), dp(16), dp(12));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);
        int maximumHeight = Math.min(dp(560),
            (int) (getResources().getDisplayMetrics().heightPixels * 0.68f));
        scroll.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, maximumHeight
        ));
        AlertDialog.Builder builder = dialogBuilder()
            .setTitle(entry.name)
            .setView(scroll);
        if (editable) {
            builder.setNegativeButton("Close", null)
                .setPositiveButton("Edit", (dialog, choice) -> showTextEditor(entry, text));
        } else {
            builder.setPositiveButton("Close", null);
        }
        builder.show();
    }

    private void showTextEditor(Entry entry, String text) {
        EditText editor = new EditText(this);
        editor.setText(text);
        editor.setTextColor(getColor(R.color.primary_text));
        editor.setTextSize(13);
        editor.setTypeface(android.graphics.Typeface.MONOSPACE);
        editor.setGravity(Gravity.TOP | Gravity.START);
        editor.setInputType(InputType.TYPE_CLASS_TEXT
            | InputType.TYPE_TEXT_FLAG_MULTI_LINE
            | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        editor.setPadding(dp(16), dp(12), dp(16), dp(12));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(editor);
        int maximumHeight = Math.min(dp(560),
            (int) (getResources().getDisplayMetrics().heightPixels * 0.68f));
        scroll.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, maximumHeight
        ));

        AlertDialog dialog = dialogBuilder()
            .setTitle(entry.name)
            .setView(scroll)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null)
            .create();
        dialog.setOnShowListener(ignored -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setOnClickListener(view -> {
                save.setEnabled(false);
                save.setText("Saving...");
                saveTextFile(entry, editor.getText().toString(), dialog, save);
            });
        });
        dialog.show();
    }

    private void saveTextFile(
        Entry entry, String text, AlertDialog editorDialog, Button saveButton
    ) {
        status.setText("Saving " + entry.name + "...");
        fileExecutor.execute(() -> {
            Path temporaryFile = null;
            try {
                File target = new File(entry.documentId);
                if (!target.isFile()) {
                    throw new IOException("The file no longer exists");
                }
                if (target.length() != entry.size || target.lastModified() != entry.modified) {
                    throw new IOException("The file changed while it was being edited");
                }
                File parent = target.getParentFile();
                if (parent == null || !parent.isDirectory()) {
                    throw new IOException("The parent folder is unavailable");
                }

                TextEncoding encoding = readTextEncoding(target);
                byte[] encodedText = text.getBytes(encoding.charset);
                if (encodedText.length > TEXT_PREVIEW_LIMIT_BYTES) {
                    throw new IOException("Edited text exceeds the 4 MB limit");
                }
                temporaryFile = Files.createTempFile(
                    parent.toPath(), "." + target.getName() + ".", ".tmp"
                );
                boolean saved = false;
                try {
                    try (OutputStream output = Files.newOutputStream(temporaryFile)) {
                        if (encoding.byteOrderMark.length > 0) {
                            output.write(encoding.byteOrderMark);
                        }
                        output.write(encodedText);
                    }
                    try (FileOutputStream output =
                        new FileOutputStream(temporaryFile.toFile(), true)) {
                        output.getFD().sync();
                    }
                    try {
                        if (target.length() != entry.size
                            || target.lastModified() != entry.modified) {
                            throw new IOException("The file changed while it was being edited");
                        }
                        Files.move(temporaryFile, target.toPath(),
                            StandardCopyOption.ATOMIC_MOVE,
                            StandardCopyOption.REPLACE_EXISTING);
                    } catch (AtomicMoveNotSupportedException exception) {
                        Files.move(temporaryFile, target.toPath(),
                            StandardCopyOption.REPLACE_EXISTING);
                    }
                    saved = true;
                } finally {
                    if (!saved) {
                        Files.deleteIfExists(temporaryFile);
                    }
                }

                runOnUiThread(() -> {
                    if (editorDialog.isShowing()) {
                        editorDialog.dismiss();
                    }
                    status.setText("Saved " + entry.name);
                    Toast.makeText(this, "Text file saved", Toast.LENGTH_SHORT).show();
                    if ("storage".equals(currentPage)) {
                        refresh();
                    }
                });
            } catch (IOException | SecurityException exception) {
                runOnUiThread(() -> {
                    if (editorDialog.isShowing()) {
                        saveButton.setEnabled(true);
                        saveButton.setText("Save");
                    }
                    showError("Could not save " + entry.name, exception);
                });
            }
        });
    }

    private TextEncoding readTextEncoding(File file) throws IOException {
        byte[] prefix = new byte[3];
        int count = 0;
        try (InputStream input = new FileInputStream(file)) {
            while (count < prefix.length) {
                int read = input.read(prefix, count, prefix.length - count);
                if (read == -1) {
                    break;
                }
                count += read;
            }
        }
        if (count >= 3 && (prefix[0] & 0xFF) == 0xEF
            && (prefix[1] & 0xFF) == 0xBB && (prefix[2] & 0xFF) == 0xBF) {
            return new TextEncoding(StandardCharsets.UTF_8, new byte[] {
                (byte) 0xEF, (byte) 0xBB, (byte) 0xBF
            });
        }
        if (count >= 2 && (prefix[0] & 0xFF) == 0xFF
            && (prefix[1] & 0xFF) == 0xFE) {
            return new TextEncoding(StandardCharsets.UTF_16LE, new byte[] {
                (byte) 0xFF, (byte) 0xFE
            });
        }
        if (count >= 2 && (prefix[0] & 0xFF) == 0xFE
            && (prefix[1] & 0xFF) == 0xFF) {
            return new TextEncoding(StandardCharsets.UTF_16BE, new byte[] {
                (byte) 0xFE, (byte) 0xFF
            });
        }
        return new TextEncoding(StandardCharsets.UTF_8, new byte[0]);
    }

    private void previewImage(Entry entry) {
        List<Entry> imageEntries = new ArrayList<>();
        int imageIndex = -1;
        for (Entry candidate : visibleEntries) {
            if (isImageEntry(candidate)) {
                if (candidate.documentId.equals(entry.documentId)) {
                    imageIndex = imageEntries.size();
                }
                imageEntries.add(candidate);
            }
        }
        if (imageIndex < 0) {
            imageEntries.clear();
            imageEntries.add(entry);
            imageIndex = 0;
        }
        previewImage(imageEntries, imageIndex);
    }

    private void previewImage(List<Entry> imageEntries, int imageIndex) {
        previewImage(imageEntries, imageIndex, null);
    }

    private void previewImage(
        List<Entry> imageEntries, int imageIndex, ImageViewerState replacingViewer
    ) {
        Entry entry = imageEntries.get(imageIndex);
        Uri uri = documentUri(entry);
        if (replacingViewer != null && replacingViewer.pendingImageLoad != null) {
            replacingViewer.pendingImageLoad.cancel(true);
        }
        int requestId = replacingViewer == null
            ? 0 : ++replacingViewer.pendingPreviewRequest;
        Future<?> imageLoad = imageExecutor.submit(() -> {
            try {
                ImagePreviewResult preview = loadPreviewImage(uri);
                runOnUiThread(() -> {
                    if (replacingViewer != null) {
                        if (!replacingViewer.dialog.isShowing()
                            || replacingViewer.pendingPreviewRequest != requestId) {
                            preview.bitmap.recycle();
                            return;
                        }
                        replacingViewer.pendingImageLoad = null;
                        updateImageViewer(replacingViewer, entry, preview, imageIndex);
                        return;
                    }
                    showImagePreview(entry, preview, imageEntries, imageIndex);
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    if (replacingViewer == null) {
                        openFile(entry);
                    } else if (replacingViewer.dialog.isShowing()
                        && replacingViewer.pendingPreviewRequest == requestId) {
                        replacingViewer.pendingImageLoad = null;
                        showError("Could not preview " + entry.name, exception);
                    }
                });
            }
        });
        if (replacingViewer != null) {
            replacingViewer.pendingImageLoad = imageLoad;
        }
    }

    private ImagePreviewResult loadPreviewImage(Uri uri) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IOException("The image could not be read");
            }
            BitmapFactory.decodeStream(input, null, options);
        }
        if (options.outWidth <= 0 || options.outHeight <= 0) {
            throw new IOException("The file is not a supported image");
        }
        int imageWidth = options.outWidth;
        int imageHeight = options.outHeight;
        int maximumDimension = dp(480);
        int sampleSize = 1;
        while (options.outWidth / sampleSize > maximumDimension
            || options.outHeight / sampleSize > maximumDimension) {
            sampleSize *= 2;
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = sampleSize;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IOException("The image could not be read");
            }
            Bitmap bitmap = BitmapFactory.decodeStream(input, null, options);
            if (bitmap == null) {
                throw new IOException("The file is not a supported image");
            }
            return new ImagePreviewResult(bitmap, imageWidth, imageHeight);
        }
    }

    private void showImagePreview(
        Entry entry, ImagePreviewResult preview, List<Entry> imageEntries, int imageIndex
    ) {
        LinearLayout title = new LinearLayout(this);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(8), dp(6), dp(8), dp(4));

        ImageView fileIcon = new ImageView(this);
        fileIcon.setImageResource(fileIconResource(entry.name));
        fileIcon.setPadding(dp(8), dp(8), dp(8), dp(8));
        fileIcon.setBackground(roundedBackground(getColor(R.color.glass_surface), dp(18)));
        title.addView(fileIcon, new LinearLayout.LayoutParams(dp(38), dp(38)));

        LinearLayout titleText = new LinearLayout(this);
        titleText.setOrientation(LinearLayout.VERTICAL);
        titleText.setPadding(dp(8), 0, dp(4), 0);
        TextView name = makeText("", 14, R.color.primary_text);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleText.addView(name);
        TextView summary = makeText("", 10, R.color.secondary_text);
        summary.setSingleLine(true);
        summary.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleText.addView(summary);
        title.addView(titleText, new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        ImageView headerShare = addImageViewerAction(title, android.R.drawable.ic_menu_share,
            "Share image", () -> {});
        ImageView bookmarkButton = addImageViewerAction(title,
            android.R.drawable.btn_star_big_off,
            "Bookmark file",
            () -> {});
        ImageView detailsButton = addImageViewerAction(
            title, android.R.drawable.ic_menu_info_details, "File details", () -> {}
        );
        ImageView moreButton = addImageViewerAction(
            title, android.R.drawable.ic_menu_more, "More file actions", () -> {}
        );

        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FrameLayout imageFrame = new FrameLayout(this);
        imageFrame.setBackground(roundedBackground(Color.WHITE, dp(12)));
        imageFrame.setClipToOutline(true);
        int imageHeight = Math.min(dp(470),
            (int) (getResources().getDisplayMetrics().heightPixels * 0.48f));
        imageFrame.addView(image, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        ImageView previousImage = null;
        ImageView nextImage = null;
        if (imageEntries.size() > 1) {
            previousImage = addImageNavigationArrow(
                imageFrame,
                R.drawable.image_viewer_arrow_left,
                "Previous image",
                true,
                Gravity.CENTER_VERTICAL | Gravity.LEFT
            );
            nextImage = addImageNavigationArrow(
                imageFrame,
                R.drawable.image_viewer_arrow_right,
                "Next image",
                true,
                Gravity.CENTER_VERTICAL | Gravity.RIGHT
            );
        }

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(8), 0, dp(8), dp(8));
        content.addView(imageFrame, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, imageHeight
        ));

        LinearLayout metadata = new LinearLayout(this);
        metadata.setOrientation(LinearLayout.VERTICAL);
        metadata.setPadding(dp(8), dp(8), dp(8), dp(8));
        metadata.setBackground(roundedBackground(
            getColor(R.color.card_background), dp(12)
        ));
        LinearLayout.LayoutParams metadataParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        metadataParams.setMargins(0, dp(8), 0, 0);
        content.addView(metadata, metadataParams);

        LinearLayout chips = new LinearLayout(this);
        chips.setGravity(Gravity.CENTER_VERTICAL);
        metadata.addView(chips);
        TextView path = makeText("", 10, R.color.secondary_text);
        path.setSingleLine(true);
        path.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        path.setPadding(dp(2), dp(5), dp(2), 0);
        metadata.addView(path);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(44)
        );
        footerParams.setMargins(0, dp(8), 0, 0);
        content.addView(footer, footerParams);
        ImageView footerEdit = addImageViewerAction(
            footer, android.R.drawable.ic_menu_edit, "Edit image", () -> {}
        );
        ImageView footerShare = addImageViewerAction(
            footer, android.R.drawable.ic_menu_share, "Share image", () -> {}
        );
        View spacer = new View(this);
        footer.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));
        Button close = new Button(this);
        close.setText("×  Close");
        styleButton(close);
        footer.addView(close, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)
        ));

        AlertDialog dialog = dialogBuilder()
            .setCustomTitle(title)
            .setView(content)
            .create();

        ImageViewerState viewer = new ImageViewerState();
        viewer.dialog = dialog;
        viewer.imageEntries = imageEntries;
        viewer.fileIcon = fileIcon;
        viewer.name = name;
        viewer.summary = summary;
        viewer.image = image;
        viewer.chips = chips;
        viewer.path = path;
        viewer.headerShare = headerShare;
        viewer.bookmarkButton = bookmarkButton;
        viewer.detailsButton = detailsButton;
        viewer.moreButton = moreButton;
        viewer.footerEdit = footerEdit;
        viewer.footerShare = footerShare;
        viewer.previousImage = previousImage;
        viewer.nextImage = nextImage;

        close.setOnClickListener(view -> dialog.dismiss());
        if (previousImage != null) {
            previousImage.setOnClickListener(view -> {
                int previousIndex = viewer.imageIndex - 1;
                if (previousIndex >= 0) {
                    previewImage(imageEntries, previousIndex, viewer);
                }
            });
        }
        if (nextImage != null) {
            nextImage.setOnClickListener(view -> {
                int nextIndex = viewer.imageIndex + 1;
                if (nextIndex < imageEntries.size()) {
                    previewImage(imageEntries, nextIndex, viewer);
                }
            });
        }
        dialog.setOnDismissListener(ignored -> {
            viewer.pendingPreviewRequest++;
            if (viewer.pendingImageLoad != null) {
                viewer.pendingImageLoad.cancel(true);
                viewer.pendingImageLoad = null;
            }
            image.setImageDrawable(null);
            if (viewer.preview != null && !viewer.preview.bitmap.isRecycled()) {
                viewer.preview.bitmap.recycle();
            }
        });
        updateImageViewer(viewer, entry, preview, imageIndex);
        dialog.show();
    }

    private void updateImageViewer(
        ImageViewerState viewer, Entry entry, ImagePreviewResult preview, int imageIndex
    ) {
        Bitmap oldBitmap = viewer.preview == null ? null : viewer.preview.bitmap;
        viewer.entry = entry;
        viewer.preview = preview;
        viewer.imageIndex = imageIndex;

        viewer.fileIcon.setImageResource(fileIconResource(entry.name));
        viewer.name.setText(entry.name);
        String fileType = extension(entry.name).toUpperCase(Locale.ROOT);
        String displayType = fileType.isEmpty() ? "FILE" : fileType;
        String modified = entry.modified <= 0 ? "Unknown"
            : formatDate(entry.modified) + ", "
                + android.text.format.DateFormat.getTimeFormat(this)
                    .format(new Date(entry.modified));
        viewer.summary.setText(
            displayType + " · " + formatSize(entry.size) + " · "
                + preview.width + " × " + preview.height + " · " + modified
        );
        viewer.image.setImageBitmap(preview.bitmap);
        viewer.chips.removeAllViews();
        addMetadataChip(viewer.chips, formatSize(entry.size));
        addMetadataChip(viewer.chips, preview.width + " × " + preview.height);
        addMetadataChip(viewer.chips, displayType);
        viewer.path.setText(new File(entry.documentId).getParent());

        viewer.headerShare.setContentDescription("Share " + entry.name);
        viewer.headerShare.setOnClickListener(view -> shareEntry(viewer.entry));
        boolean fileBookmarked = isFileBookmarked(new File(entry.documentId));
        viewer.bookmarkButton.setImageResource(fileBookmarked
            ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
        viewer.bookmarkButton.setColorFilter(getColor(fileBookmarked
            ? R.color.rusty_orange : R.color.secondary_text));
        viewer.bookmarkButton.setContentDescription(fileBookmarked
            ? "Remove file bookmark" : "Bookmark file");
        viewer.bookmarkButton.setOnClickListener(view -> {
            boolean bookmarked = toggleFileBookmark(new File(viewer.entry.documentId));
            viewer.bookmarkButton.setImageResource(bookmarked
                ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);
            viewer.bookmarkButton.setColorFilter(getColor(bookmarked
                ? R.color.rusty_orange : R.color.secondary_text));
            viewer.bookmarkButton.setContentDescription(bookmarked
                ? "Remove file bookmark" : "Bookmark file");
        });
        viewer.detailsButton.setOnClickListener(view -> showEntryDetails(viewer.entry));
        viewer.moreButton.setOnClickListener(view -> showEntryActions(viewer.entry));
        viewer.footerEdit.setOnClickListener(view -> editImageEntry(viewer.entry));
        viewer.footerShare.setContentDescription("Share " + entry.name);
        viewer.footerShare.setOnClickListener(view -> shareEntry(viewer.entry));

        if (viewer.previousImage != null) {
            boolean enabled = imageIndex > 0;
            viewer.previousImage.setEnabled(enabled);
            viewer.previousImage.setAlpha(enabled ? 1f : 0.38f);
        }
        if (viewer.nextImage != null) {
            boolean enabled = imageIndex + 1 < viewer.imageEntries.size();
            viewer.nextImage.setEnabled(enabled);
            viewer.nextImage.setAlpha(enabled ? 1f : 0.38f);
        }
        if (oldBitmap != null && oldBitmap != preview.bitmap && !oldBitmap.isRecycled()) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (!oldBitmap.isRecycled()) {
                    oldBitmap.recycle();
                }
            }, 120);
        }
    }

    private ImageView addImageNavigationArrow(
        FrameLayout parent, int iconResource, String description, boolean enabled, int gravity
    ) {
        ImageView button = new ImageView(this);
        button.setImageResource(iconResource);
        button.setContentDescription(description);
        button.setScaleType(ImageView.ScaleType.FIT_CENTER);
        button.setPadding(dp(11), dp(11), dp(11), dp(11));
        button.setBackground(roundedBackground(
            getColor(R.color.glass_surface), dp(21)
        ));
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.38f);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            dp(42), dp(42), gravity
        );
        params.leftMargin = dp(8);
        params.rightMargin = dp(8);
        parent.addView(button, params);
        return button;
    }

    private ImageView addImageViewerAction(
        LinearLayout parent, int iconResource, String description, Runnable action
    ) {
        ImageView button = new ImageView(this);
        button.setImageResource(iconResource);
        button.setColorFilter(getColor(R.color.secondary_text));
        button.setContentDescription(description);
        button.setPadding(dp(7), dp(7), dp(7), dp(7));
        button.setBackground(roundedBackground(
            getColor(R.color.glass_surface), dp(18)
        ));
        button.setOnClickListener(view -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(36), dp(36));
        params.setMargins(dp(1), 0, dp(1), 0);
        parent.addView(button, params);
        return button;
    }

    private TextView addMetadataChip(LinearLayout parent, String label) {
        TextView chip = makeText(label, 10, R.color.primary_text);
        chip.setPadding(dp(8), dp(4), dp(8), dp(4));
        chip.setBackground(roundedBackground(getColor(R.color.glass_surface), dp(8)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, dp(4), 0);
        parent.addView(chip, params);
        return chip;
    }

    private void setVideoFullscreenWindow(
        Window window,
        boolean fullscreen,
        int originalSystemUiVisibility,
        int originalDisplayCutoutMode
    ) {
        View decor = window.getDecorView();
        if (fullscreen) {
            window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            window.setDimAmount(0f);
            WindowManager.LayoutParams attributes = window.getAttributes();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                attributes.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                window.setBackgroundBlurRadius(0);
                attributes.flags &= ~WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
            }
            window.setAttributes(attributes);
            window.addFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN
                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            );
            int systemUiFlags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            decor.setSystemUiVisibility(systemUiFlags);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false);
                android.view.WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    controller.setSystemBarsBehavior(
                        android.view.WindowInsetsController
                            .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    );
                    controller.hide(android.view.WindowInsets.Type.systemBars());
                }
            }
            return;
        }

        window.clearFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        );
        window.setBackgroundDrawable(getDrawable(R.drawable.glass_panel).mutate());
        window.setDimAmount(0.35f);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.layoutInDisplayCutoutMode = originalDisplayCutoutMode;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                window.setBackgroundBlurRadius(dp(40));
                attributes.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
            }
            window.setAttributes(attributes);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(true);
            android.view.WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.show(android.view.WindowInsets.Type.systemBars());
            }
        }
        decor.setSystemUiVisibility(originalSystemUiVisibility);
    }

    private void previewVideo(Entry entry) {
        File file = new File(entry.documentId);
        if (!file.isFile() || !file.canRead()) {
            showError("This video cannot be read", new IOException(file.getAbsolutePath()));
            return;
        }

        LinearLayout title = new LinearLayout(this);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(8), dp(6), dp(8), dp(4));
        ImageView fileIcon = new ImageView(this);
        fileIcon.setImageResource(R.drawable.icon_video);
        fileIcon.setPadding(dp(8), dp(8), dp(8), dp(8));
        fileIcon.setBackground(roundedBackground(getColor(R.color.glass_surface), dp(18)));
        title.addView(fileIcon, new LinearLayout.LayoutParams(dp(38), dp(38)));

        LinearLayout titleText = new LinearLayout(this);
        titleText.setOrientation(LinearLayout.VERTICAL);
        titleText.setPadding(dp(8), 0, dp(4), 0);
        TextView name = makeText(entry.name, 14, R.color.primary_text);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleText.addView(name);
        String fileType = extension(entry.name).toUpperCase(Locale.ROOT);
        String displayType = fileType.isEmpty() ? "VIDEO" : fileType;
        String modified = entry.modified <= 0 ? "Unknown"
            : formatDate(entry.modified) + ", "
                + android.text.format.DateFormat.getTimeFormat(this)
                    .format(new Date(entry.modified));
        TextView summary = makeText(
            displayType + " · " + formatSize(entry.size) + " · " + modified,
            10, R.color.secondary_text
        );
        summary.setSingleLine(true);
        summary.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titleText.addView(summary);
        title.addView(titleText, new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        addImageViewerAction(title, android.R.drawable.ic_menu_share,
            "Share " + entry.name, () -> shareEntry(entry));
        boolean initiallyBookmarked = isFileBookmarked(file);
        ImageView bookmarkButton = addImageViewerAction(title,
            initiallyBookmarked
                ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off,
            initiallyBookmarked ? "Remove file bookmark" : "Bookmark file",
            () -> {});
        bookmarkButton.setColorFilter(getColor(initiallyBookmarked
            ? R.color.rusty_orange : R.color.secondary_text));
        addImageViewerAction(title, android.R.drawable.ic_menu_info_details,
            "File details", () -> showEntryDetails(entry));
        addImageViewerAction(title, android.R.drawable.ic_menu_more,
            "More file actions", () -> showEntryActions(entry));

        TextureView videoView = new TextureView(this);
        FrameLayout videoFrame = new FrameLayout(this);
        videoFrame.setBackground(roundedBackground(Color.BLACK, dp(12)));
        videoFrame.setClipToOutline(true);
        videoFrame.addView(videoView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        int availableWidth = getResources().getDisplayMetrics().widthPixels - dp(72);
        int maxVideoHeight = Math.min(dp(420),
            (int) (getResources().getDisplayMetrics().heightPixels * 0.38f));
        int initialVideoHeight = Math.min(maxVideoHeight,
            Math.max(dp(160), availableWidth * 9 / 16));
        int[] normalVideoHeight = { initialVideoHeight };
        LinearLayout.LayoutParams videoFrameParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, initialVideoHeight
        );
        videoFrameParams.setMargins(0, 0, 0, dp(8));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(8), 0, dp(8), dp(8));
        content.addView(videoFrame, videoFrameParams);

        View tapOverlay = new View(this);
        tapOverlay.setBackgroundColor(Color.TRANSPARENT);
        FrameLayout controls = new FrameLayout(this);
        videoFrame.addView(tapOverlay, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        ImageView playPause = new ImageView(this);
        playPause.setImageResource(R.drawable.video_play);
        playPause.setContentDescription("Play video");
        playPause.setPadding(dp(17), dp(17), dp(17), dp(17));
        playPause.setBackground(roundedBackground(Color.argb(150, 16, 20, 25), dp(34)));
        FrameLayout.LayoutParams playParams = new FrameLayout.LayoutParams(
            dp(64), dp(64), Gravity.CENTER
        );
        controls.addView(playPause, playParams);

        LinearLayout playbackBar = new LinearLayout(this);
        playbackBar.setGravity(Gravity.CENTER_VERTICAL);
        playbackBar.setPadding(dp(8), 0, dp(6), 0);
        playbackBar.setBackground(roundedBackground(Color.argb(170, 12, 14, 17), dp(10)));
        FrameLayout.LayoutParams playbackBarParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(44), Gravity.BOTTOM
        );
        playbackBarParams.setMargins(dp(8), 0, dp(8), dp(8));
        controls.addView(playbackBar, playbackBarParams);

        TextView positionLabel = makeText("00:00", 11, android.R.color.white);
        positionLabel.setGravity(Gravity.CENTER);
        playbackBar.addView(positionLabel, new LinearLayout.LayoutParams(dp(42),
            ViewGroup.LayoutParams.MATCH_PARENT));
        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(1);
        seekBar.setProgressTintList(ColorStateList.valueOf(Color.WHITE));
        seekBar.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(0x99FFFFFF));
        playbackBar.addView(seekBar, new LinearLayout.LayoutParams(
            0, dp(36), 1
        ));
        TextView durationLabel = makeText("00:00", 11, android.R.color.white);
        durationLabel.setGravity(Gravity.CENTER);
        playbackBar.addView(durationLabel, new LinearLayout.LayoutParams(dp(42),
            ViewGroup.LayoutParams.MATCH_PARENT));

        ImageView volumeControl = new ImageView(this);
        volumeControl.setImageResource(R.drawable.video_volume_on);
        volumeControl.setContentDescription("Mute video");
        volumeControl.setPadding(dp(8), dp(8), dp(8), dp(8));
        playbackBar.addView(volumeControl, new LinearLayout.LayoutParams(dp(38), dp(40)));
        ImageView fullscreenControl = new ImageView(this);
        fullscreenControl.setImageResource(R.drawable.video_fullscreen);
        fullscreenControl.setContentDescription("Enter fullscreen");
        fullscreenControl.setPadding(dp(8), dp(8), dp(8), dp(8));
        playbackBar.addView(fullscreenControl,
            new LinearLayout.LayoutParams(dp(38), dp(40)));
        FrameLayout.LayoutParams controlsParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        );
        videoFrame.addView(controls, controlsParams);

        LinearLayout metadata = new LinearLayout(this);
        metadata.setOrientation(LinearLayout.VERTICAL);
        metadata.setPadding(dp(8), dp(8), dp(8), dp(8));
        metadata.setBackground(roundedBackground(
            getColor(R.color.card_background), dp(12)
        ));
        LinearLayout.LayoutParams metadataParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        metadataParams.setMargins(0, 0, 0, 0);
        content.addView(metadata, metadataParams);
        LinearLayout chips = new LinearLayout(this);
        chips.setGravity(Gravity.CENTER_VERTICAL);
        addMetadataChip(chips, formatSize(entry.size));
        TextView resolutionChip = addMetadataChip(chips, "Loading resolution");
        addMetadataChip(chips, displayType);
        TextView frameRateChip = addMetadataChip(chips, "FPS —");
        metadata.addView(chips);
        TextView path = makeText(file.getParent(), 10, R.color.secondary_text);
        path.setSingleLine(true);
        path.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        path.setPadding(dp(2), dp(5), dp(2), 0);
        metadata.addView(path);

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(44)
        );
        footerParams.setMargins(0, dp(8), 0, 0);
        content.addView(footer, footerParams);
        ImageView footerVolume = addImageViewerAction(
            footer, R.drawable.video_volume_on, "Mute video", () -> {});
        addImageViewerAction(footer, android.R.drawable.ic_menu_share,
            "Share " + entry.name, () -> shareEntry(entry));
        View spacer = new View(this);
        footer.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));
        Button close = new Button(this);
        close.setText("×  Close");
        styleButton(close);
        footer.addView(close, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)
        ));
        content.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        Handler handler = new Handler(Looper.getMainLooper());
        AlertDialog[] dialogRef = new AlertDialog[1];
        MediaPlayer[] playerRef = new MediaPlayer[1];
        Surface[] surfaceRef = new Surface[1];
        boolean[] muted = { false };
        boolean[] seeking = { false };
        boolean[] fullscreen = { false };
        boolean[] playerPrepared = { false };
        int[] videoDimensions = { 0, 0 };
        videoView.addOnLayoutChangeListener((view, left, top, right, bottom,
                                             oldLeft, oldTop, oldRight, oldBottom) -> {
            if (fullscreen[0]) {
                fitVideoTexture(videoView, videoFrame,
                    videoDimensions[0], videoDimensions[1]);
            }
        });
        int originalRequestedOrientation = getRequestedOrientation();
        int[] originalSystemUiVisibility = { 0 };
        int[] originalDisplayCutoutMode = {
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
        };
        String[] resolutionDescription = { "" };
        String[] frameRateDescription = { "" };
        ImageView finalBookmarkButton = bookmarkButton;
        Runnable updateHeaderSummary = () -> {
            StringBuilder details = new StringBuilder(displayType)
                .append(" · ").append(formatSize(entry.size));
            if (!resolutionDescription[0].isEmpty()) {
                details.append(" · ").append(resolutionDescription[0]);
            }
            if (!frameRateDescription[0].isEmpty()) {
                details.append(" · ").append(frameRateDescription[0]);
            }
            details.append(" · ").append(modified);
            summary.setText(details);
        };
        Runnable updateVideoSize = () -> {
            int width = videoDimensions[0];
            int height = videoDimensions[1];
            if (width <= 0 || height <= 0) {
                return;
            }
            String resolution = width + " × " + height;
            resolutionDescription[0] = resolution;
            resolutionChip.setText(resolution);
            updateHeaderSummary.run();
            normalVideoHeight[0] = Math.min(maxVideoHeight,
                Math.max(dp(160), availableWidth * height / width));
            if (!fullscreen[0]) {
                videoFrameParams.height = normalVideoHeight[0];
                videoFrame.setLayoutParams(videoFrameParams);
            }
            if (fullscreen[0]) {
                videoFrame.post(() -> fitVideoTexture(videoView, videoFrame, width, height));
            } else {
                applyVideoTextureTransform(videoView, width, height);
            }
        };
        Runnable toggleMute = () -> {
            muted[0] = !muted[0];
            if (playerRef[0] != null && playerPrepared[0]) {
                float volume = muted[0] ? 0f : 1f;
                playerRef[0].setVolume(volume, volume);
            }
            int icon = muted[0] ? R.drawable.video_volume_off : R.drawable.video_volume_on;
            String description = muted[0] ? "Unmute video" : "Mute video";
            volumeControl.setImageResource(icon);
            footerVolume.setImageResource(icon);
            volumeControl.setContentDescription(description);
            footerVolume.setContentDescription(description);
        };
        volumeControl.setOnClickListener(view -> toggleMute.run());
        footerVolume.setOnClickListener(view -> toggleMute.run());

        Runnable toggleFullscreen = () -> {
            AlertDialog activeDialog = dialogRef[0];
            if (activeDialog == null || activeDialog.getWindow() == null) {
                return;
            }
            if (!fullscreen[0]) {
                fullscreen[0] = true;
                title.setVisibility(View.GONE);
                metadata.setVisibility(View.GONE);
                footer.setVisibility(View.GONE);
                content.setPadding(0, 0, 0, 0);
                videoFrame.setBackgroundColor(Color.BLACK);
                videoFrame.setClipToOutline(false);
                videoFrameParams.height = 0;
                videoFrameParams.weight = 1;
                videoFrame.setLayoutParams(videoFrameParams);
                content.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
                ));
                originalSystemUiVisibility[0] = activeDialog.getWindow().getDecorView()
                    .getSystemUiVisibility();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    originalDisplayCutoutMode[0] = activeDialog.getWindow().getAttributes()
                        .layoutInDisplayCutoutMode;
                }
                setVideoFullscreenWindow(
                    activeDialog.getWindow(),
                    true,
                    originalSystemUiVisibility[0],
                    originalDisplayCutoutMode[0]
                );
                activeDialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
                );
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
                activeDialog.getWindow().getDecorView().postDelayed(() -> {
                    if (fullscreen[0] && activeDialog.isShowing()
                        && activeDialog.getWindow() != null) {
                        setVideoFullscreenWindow(
                            activeDialog.getWindow(),
                            true,
                            originalSystemUiVisibility[0],
                            originalDisplayCutoutMode[0]
                        );
                        activeDialog.getWindow().setLayout(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        );
                        videoFrame.post(() -> fitVideoTexture(
                            videoView, videoFrame, videoDimensions[0], videoDimensions[1]
                        ));
                    }
                }, 350);
                fullscreenControl.setImageResource(R.drawable.video_fullscreen_exit);
                fullscreenControl.setContentDescription("Exit fullscreen");
            } else {
                fullscreen[0] = false;
                title.setVisibility(View.VISIBLE);
                metadata.setVisibility(View.VISIBLE);
                footer.setVisibility(View.VISIBLE);
                content.setPadding(dp(8), 0, dp(8), dp(8));
                videoFrame.setBackground(roundedBackground(Color.BLACK, dp(12)));
                videoFrame.setClipToOutline(true);
                videoFrameParams.height = normalVideoHeight[0];
                videoFrameParams.weight = 0;
                videoFrame.setLayoutParams(videoFrameParams);
                videoView.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ));
                videoView.setTransform(new Matrix());
                content.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ));
                setVideoFullscreenWindow(
                    activeDialog.getWindow(),
                    false,
                    originalSystemUiVisibility[0],
                    originalDisplayCutoutMode[0]
                );
                activeDialog.getWindow().setLayout(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT
                );
                setRequestedOrientation(originalRequestedOrientation);
                videoView.postDelayed(() -> {
                    if (!fullscreen[0]) {
                        applyVideoTextureTransform(
                            videoView, videoDimensions[0], videoDimensions[1]
                        );
                    }
                }, 350);
                fullscreenControl.setImageResource(R.drawable.video_fullscreen);
                fullscreenControl.setContentDescription("Enter fullscreen");
            }
        };
        fullscreenControl.setOnClickListener(view -> toggleFullscreen.run());
        playPause.setOnClickListener(view -> {
            MediaPlayer mediaPlayer = playerRef[0];
            if (mediaPlayer == null || !playerPrepared[0]) {
                return;
            }
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                playPause.setImageResource(R.drawable.video_play);
                playPause.setContentDescription("Play video");
            } else {
                if (mediaPlayer.getCurrentPosition() >= mediaPlayer.getDuration()) {
                    mediaPlayer.seekTo(0);
                }
                mediaPlayer.start();
                playPause.setImageResource(R.drawable.video_pause);
                playPause.setContentDescription("Pause video");
            }
        });
        tapOverlay.setOnClickListener(view -> {
            controls.setVisibility(controls.getVisibility() == View.VISIBLE
                ? View.GONE : View.VISIBLE);
        });
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    positionLabel.setText(formatVideoTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                seeking[0] = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                seeking[0] = false;
                if (playerRef[0] != null && playerPrepared[0]) {
                    playerRef[0].seekTo(bar.getProgress());
                }
            }
        });

        AlertDialog dialog = dialogBuilder()
            .setCustomTitle(title)
            .setView(content)
            .create();
        dialogRef[0] = dialog;
        Runnable updateProgress = new Runnable() {
            @Override
            public void run() {
                MediaPlayer mediaPlayer = playerRef[0];
                if (!dialog.isShowing() || mediaPlayer == null || !playerPrepared[0]) {
                    return;
                }
                int duration = mediaPlayer.getDuration();
                int position = mediaPlayer.getCurrentPosition();
                if (duration > 0) {
                    seekBar.setMax(duration);
                    if (!seeking[0]) {
                        seekBar.setProgress(position);
                        positionLabel.setText(formatVideoTime(position));
                    }
                    durationLabel.setText(formatVideoTime(duration));
                }
                handler.postDelayed(this, 500);
            }
        };
        close.setOnClickListener(view -> dialog.dismiss());
        finalBookmarkButton.setOnClickListener(view -> {
            boolean bookmarked = toggleFileBookmark(file);
            finalBookmarkButton.setImageResource(bookmarked
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off);
            finalBookmarkButton.setColorFilter(getColor(bookmarked
                ? R.color.rusty_orange : R.color.secondary_text));
            finalBookmarkButton.setContentDescription(bookmarked
                ? "Remove file bookmark" : "Bookmark file");
        });
        dialog.setOnKeyListener((activeDialog, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && fullscreen[0]) {
                if (event.getAction() == KeyEvent.ACTION_UP) {
                    toggleFullscreen.run();
                }
                return true;
            }
            return false;
        });
        videoView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(
                SurfaceTexture texture, int width, int height
            ) {
                Surface surface = new Surface(texture);
                surfaceRef[0] = surface;
                MediaPlayer mediaPlayer = playerRef[0];
                if (mediaPlayer != null) {
                    try {
                        mediaPlayer.setSurface(surface);
                    } catch (IllegalStateException exception) {
                        showError("Could not reconnect the video display", exception);
                    }
                    return;
                }

                mediaPlayer = new MediaPlayer();
                playerRef[0] = mediaPlayer;
                mediaPlayer.setOnPreparedListener(preparedPlayer -> {
                    if (!dialog.isShowing()) {
                        return;
                    }
                    playerPrepared[0] = true;
                    if (muted[0]) {
                        preparedPlayer.setVolume(0f, 0f);
                    }
                    int duration = preparedPlayer.getDuration();
                    seekBar.setMax(Math.max(1, duration));
                    durationLabel.setText(formatVideoTime(duration));
                    videoDimensions[0] = preparedPlayer.getVideoWidth();
                    videoDimensions[1] = preparedPlayer.getVideoHeight();
                    if (videoDimensions[0] > 0 && videoDimensions[1] > 0) {
                        updateVideoSize.run();
                    } else {
                        resolutionChip.setText("Resolution unavailable");
                    }
                    preparedPlayer.start();
                    playPause.setImageResource(R.drawable.video_pause);
                    playPause.setContentDescription("Pause video");
                    handler.post(updateProgress);
                });
                mediaPlayer.setOnVideoSizeChangedListener((player, videoWidth, videoHeight) -> {
                    videoDimensions[0] = videoWidth;
                    videoDimensions[1] = videoHeight;
                    updateVideoSize.run();
                });
                mediaPlayer.setOnCompletionListener(player -> {
                    playPause.setImageResource(R.drawable.video_play);
                    playPause.setContentDescription("Replay video");
                    seekBar.setProgress(seekBar.getMax());
                });
                mediaPlayer.setOnErrorListener((player, what, extra) -> {
                    playerPrepared[0] = false;
                    handler.removeCallbacks(updateProgress);
                    if (dialog.isShowing()) {
                        showError("This device could not play this video format or codec.",
                            new IOException("MediaPlayer error " + what + ", " + extra));
                    }
                    return true;
                });
                try {
                    mediaPlayer.setDataSource(file.getAbsolutePath());
                    mediaPlayer.setSurface(surface);
                    mediaPlayer.prepareAsync();
                } catch (IOException | IllegalArgumentException | SecurityException
                         | IllegalStateException exception) {
                    playerPrepared[0] = false;
                    playerRef[0] = null;
                    mediaPlayer.release();
                    if (dialog.isShowing()) {
                        showError("Could not start video playback", exception);
                    }
                }
            }

            @Override
            public void onSurfaceTextureSizeChanged(
                SurfaceTexture texture, int width, int height
            ) {
                if (fullscreen[0]) {
                    fitVideoTexture(
                        videoView, videoFrame, videoDimensions[0], videoDimensions[1]
                    );
                } else {
                    applyVideoTextureTransform(
                        videoView, videoDimensions[0], videoDimensions[1]
                    );
                }
            }

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture texture) {
                if (playerRef[0] != null && playerPrepared[0]) {
                    try {
                        playerRef[0].setSurface(null);
                    } catch (IllegalStateException exception) {
                        showError("Could not detach the video display", exception);
                    }
                }
                if (surfaceRef[0] != null) {
                    surfaceRef[0].release();
                    surfaceRef[0] = null;
                }
                return true;
            }

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture texture) {}
        });
        dialog.setOnDismissListener(ignored -> {
            handler.removeCallbacks(updateProgress);
            playerPrepared[0] = false;
            if (fullscreen[0]) {
                fullscreen[0] = false;
                setRequestedOrientation(originalRequestedOrientation);
                if (dialog.getWindow() != null) {
                    setVideoFullscreenWindow(
                        dialog.getWindow(),
                        false,
                        originalSystemUiVisibility[0],
                        originalDisplayCutoutMode[0]
                    );
                }
            }
            if (playerRef[0] != null) {
                playerRef[0].release();
                playerRef[0] = null;
            }
            if (surfaceRef[0] != null) {
                surfaceRef[0].release();
                surfaceRef[0] = null;
            }
        });
        dialog.show();
        content.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        dialog.getWindow().setLayout(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        );
        fileExecutor.execute(() -> {
            String frameRate;
            try {
                frameRate = readVideoFrameRate(file);
            } catch (IOException exception) {
                runOnUiThread(() -> {
                    if (dialog.isShowing()) {
                        frameRateChip.setVisibility(View.GONE);
                        showError("Could not read video metadata for " + entry.name, exception);
                    }
                });
                return;
            }
            runOnUiThread(() -> {
                if (!dialog.isShowing()) {
                    return;
                }
                if (frameRate == null) {
                    frameRateChip.setVisibility(View.GONE);
                    return;
                }
                frameRateDescription[0] = frameRate;
                frameRateChip.setText(frameRate);
                updateHeaderSummary.run();
            });
        });
    }

    private String readVideoFrameRate(File file) throws IOException {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(file.getAbsolutePath());
            String captureRate = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE
            );
            float frameRate = captureRate == null ? 0f : Float.parseFloat(captureRate);
            if (frameRate <= 0f && Build.VERSION.SDK_INT >= 30) {
                String frameCount = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT
                );
                String duration = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION
                );
                if (frameCount != null && duration != null) {
                    long durationMilliseconds = Long.parseLong(duration);
                    if (durationMilliseconds > 0) {
                        frameRate = Long.parseLong(frameCount) * 1000f
                            / durationMilliseconds;
                    }
                }
            }
            return frameRate > 0f ? Math.round(frameRate) + " FPS" : null;
        } catch (IllegalArgumentException | SecurityException exception) {
            return null;
        } finally {
            retriever.release();
        }
    }

    private String formatVideoTime(int milliseconds) {
        int totalSeconds = Math.max(0, milliseconds / 1000);
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        return hours > 0
            ? String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
            : String.format(Locale.ROOT, "%02d:%02d", minutes, seconds);
    }

    private void fitVideoTexture(
        TextureView texture, FrameLayout frame, int videoWidth, int videoHeight
    ) {
        int frameWidth = frame.getWidth();
        int frameHeight = frame.getHeight();
        if (videoWidth <= 0 || videoHeight <= 0 || frameWidth <= 0 || frameHeight <= 0) {
            return;
        }

        float scale = Math.min(
            (float) frameWidth / videoWidth,
            (float) frameHeight / videoHeight
        );
        int width = Math.max(1, Math.round(videoWidth * scale));
        int height = Math.max(1, Math.round(videoHeight * scale));
        ViewGroup.LayoutParams currentParams = texture.getLayoutParams();
        if (!(currentParams instanceof FrameLayout.LayoutParams)
            || currentParams.width != width || currentParams.height != height
            || ((FrameLayout.LayoutParams) currentParams).gravity != Gravity.CENTER) {
            texture.setLayoutParams(new FrameLayout.LayoutParams(
                width, height, Gravity.CENTER
            ));
        }
        texture.setTransform(new Matrix());
    }

    private void applyVideoTextureTransform(TextureView texture, int videoWidth, int videoHeight) {
        int viewWidth = texture.getWidth();
        int viewHeight = texture.getHeight();
        if (videoWidth <= 0 || videoHeight <= 0 || viewWidth <= 0 || viewHeight <= 0) {
            return;
        }
        Matrix transform = new Matrix();
        transform.setRectToRect(
            new RectF(0, 0, videoWidth, videoHeight),
            new RectF(0, 0, viewWidth, viewHeight),
            Matrix.ScaleToFit.CENTER
        );
        texture.setTransform(transform);
    }

    private void editImageEntry(Entry entry) {
        try {
            Uri uri = SharedFileProvider.uriForFile(this, new File(entry.documentId));
            Intent intent = new Intent(Intent.ACTION_EDIT);
            intent.setDataAndType(uri, entry.mimeType == null ? "image/*" : entry.mimeType);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Edit " + entry.name));
        } catch (ActivityNotFoundException | SecurityException | IOException exception) {
            showError("No compatible app could edit " + entry.name, exception);
        }
    }

    private void previewPdf(Entry entry) {
        fileExecutor.execute(() -> {
            try {
                PdfPageResult firstPage = renderPdfPage(new File(entry.documentId), 0);
                runOnUiThread(() -> showPdfViewer(entry, 0, firstPage));
            } catch (IOException | IllegalArgumentException exception) {
                runOnUiThread(() -> showError(
                    "Could not preview " + entry.name, exception
                ));
            }
        });
    }

    private PdfPageResult renderPdfPage(File file, int pageIndex) throws IOException {
        ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(
            file, ParcelFileDescriptor.MODE_READ_ONLY
        );
        PdfRenderer renderer = null;
        PdfRenderer.Page page = null;
        try {
            renderer = new PdfRenderer(descriptor);
            if (pageIndex < 0 || pageIndex >= renderer.getPageCount()) {
                throw new IOException("This PDF page is unavailable");
            }
            page = renderer.openPage(pageIndex);
            float maxWidth = getResources().getDisplayMetrics().widthPixels * 0.82f;
            float maxHeight = getResources().getDisplayMetrics().heightPixels * 0.55f;
            float scale = Math.min(2f, Math.min(
                maxWidth / page.getWidth(), maxHeight / page.getHeight()
            ));
            int width = Math.max(1, Math.round(page.getWidth() * scale));
            int height = Math.max(1, Math.round(page.getHeight() * scale));
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.eraseColor(Color.WHITE);
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            return new PdfPageResult(renderer.getPageCount(), bitmap);
        } finally {
            if (page != null) {
                page.close();
            }
            if (renderer != null) {
                renderer.close();
            }
            descriptor.close();
        }
    }

    private void showPdfViewer(Entry entry, int pageIndex, PdfPageResult firstPage) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(8), dp(6), dp(8), dp(8));

        ImageView image = new ImageView(this);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImageBitmap(firstPage.bitmap);
        ScrollView pageScroll = new ScrollView(this);
        pageScroll.addView(image, new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        int pageHeight = Math.min(dp(540),
            (int) (getResources().getDisplayMetrics().heightPixels * 0.55f));
        content.addView(pageScroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, pageHeight
        ));

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        Button previous = new Button(this);
        previous.setText("Previous");
        styleButton(previous);
        TextView pageLabel = makeText("", 12, R.color.secondary_text);
        pageLabel.setGravity(Gravity.CENTER);
        Button next = new Button(this);
        next.setText("Next");
        styleButton(next);
        LinearLayout.LayoutParams controlParams = new LinearLayout.LayoutParams(
            0, dp(44), 1
        );
        controlParams.setMargins(dp(3), dp(8), dp(3), 0);
        controls.addView(previous, new LinearLayout.LayoutParams(controlParams));
        controls.addView(pageLabel, new LinearLayout.LayoutParams(controlParams));
        controls.addView(next, new LinearLayout.LayoutParams(controlParams));
        content.addView(controls);

        AlertDialog dialog = dialogBuilder()
            .setTitle(entry.name)
            .setView(content)
            .setPositiveButton("Close", null)
            .create();
        int[] currentPage = { pageIndex };
        pageLabel.setText("Page " + (pageIndex + 1) + " of " + firstPage.pageCount);
        previous.setEnabled(pageIndex > 0);
        next.setEnabled(pageIndex + 1 < firstPage.pageCount);
        previous.setOnClickListener(view -> loadPdfPage(
            entry, currentPage[0] - 1, firstPage.pageCount,
            dialog, image, pageLabel, previous, next, currentPage
        ));
        next.setOnClickListener(view -> loadPdfPage(
            entry, currentPage[0] + 1, firstPage.pageCount,
            dialog, image, pageLabel, previous, next, currentPage
        ));
        dialog.show();
    }

    private void loadPdfPage(
        Entry entry,
        int pageIndex,
        int pageCount,
        AlertDialog dialog,
        ImageView image,
        TextView pageLabel,
        Button previous,
        Button next,
        int[] currentPage
    ) {
        previous.setEnabled(false);
        next.setEnabled(false);
        pageLabel.setText("Loading page " + (pageIndex + 1) + "...");
        fileExecutor.execute(() -> {
            try {
                PdfPageResult page = renderPdfPage(new File(entry.documentId), pageIndex);
                runOnUiThread(() -> {
                    if (!dialog.isShowing()) {
                        page.bitmap.recycle();
                        return;
                    }
                    image.setImageBitmap(page.bitmap);
                    currentPage[0] = pageIndex;
                    pageLabel.setText("Page " + (pageIndex + 1) + " of " + page.pageCount);
                    previous.setEnabled(pageIndex > 0);
                    next.setEnabled(pageIndex + 1 < page.pageCount);
                });
            } catch (IOException | IllegalArgumentException exception) {
                runOnUiThread(() -> {
                    if (dialog.isShowing()) {
                        pageLabel.setText("Could not render this PDF page");
                        previous.setEnabled(currentPage[0] > 0);
                        next.setEnabled(currentPage[0] + 1 < pageCount);
                    }
                    showError("Could not preview " + entry.name, exception);
                });
            }
        });
    }

    private void shareEntry(Entry entry) {
        if (entry.isDirectory()) {
            showEntryDetails(entry);
            return;
        }
        try {
            Uri uri = SharedFileProvider.uriForFile(this, new File(entry.documentId));
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(entry.mimeType == null ? "*/*" : entry.mimeType);
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.setClipData(ClipData.newRawUri(entry.name, uri));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share " + entry.name));
        } catch (ActivityNotFoundException | SecurityException | IOException exception) {
            showError("Could not share " + entry.name, exception);
        }
    }

    private void showEntryDetails(Entry entry) {
        String mimeType = entry.isDirectory() ? "Folder"
            : entry.mimeType == null ? "Unknown file type" : entry.mimeType;
        if (entry.isDirectory()) {
            showDirectoryDetails(entry, mimeType);
            return;
        }
        String modified = entry.modified <= 0 ? "Unknown"
            : android.text.format.DateFormat.getMediumDateFormat(this)
                .format(new Date(entry.modified));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(12), dp(18), dp(8));
        addDetailsSummary(content, entry, mimeType);
        addPanelDivider(content);
        addDetailsValueRow(content, "Type", mimeType);
        addDetailsValueRow(content, "Size", entry.size < 0 ? "Unknown" : formatSize(entry.size));
        addDetailsValueRow(content, "Modified", modified);
        addDetailsValueRow(content, "Path", entry.documentId);
        dialogBuilder()
            .setTitle("File details")
            .setView(content)
            .setPositiveButton("Close", null)
            .show();
    }

    private void addDetailsSummary(LinearLayout parent, Entry entry, String subtitle) {
        LinearLayout summary = new LinearLayout(this);
        summary.setGravity(Gravity.CENTER_VERTICAL);
        summary.setPadding(0, 0, 0, dp(12));
        ImageView icon = new ImageView(this);
        icon.setImageResource(entry.isDirectory()
            ? R.drawable.action_folder_open : fileIconResource(entry.name));
        summary.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(dp(12), 0, 0, 0);
        TextView name = makeText(entry.name, 15, R.color.primary_text);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        labels.addView(name);
        TextView type = makeText(subtitle, 12, R.color.secondary_text);
        type.setSingleLine(true);
        type.setEllipsize(android.text.TextUtils.TruncateAt.END);
        labels.addView(type);
        summary.addView(labels, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        ));
        parent.addView(summary);
    }

    private void addDetailsValueRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));
        TextView key = makeText(label, 12, R.color.secondary_text);
        row.addView(key, new LinearLayout.LayoutParams(dp(82),
            ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView text = makeText(value, 12, R.color.primary_text);
        text.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        text.setMaxLines(2);
        text.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        row.addView(text, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        ));
        parent.addView(row);
        addPanelDivider(parent);
    }

    private void showDirectoryDetails(Entry entry, String mimeType) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(12), dp(18), dp(8));
        addDetailsSummary(content, entry, mimeType);
        addPanelDivider(content);
        addDetailsValueRow(content, "Path", entry.documentId);
        LinearLayout scanRow = new LinearLayout(this);
        scanRow.setGravity(Gravity.CENTER_VERTICAL);
        scanRow.setPadding(0, dp(10), 0, dp(4));
        ImageView scanIcon = new ImageView(this);
        scanIcon.setImageResource(R.drawable.action_folder_open);
        scanIcon.setContentDescription("Folder scan in progress");
        scanRow.addView(scanIcon, new LinearLayout.LayoutParams(dp(22), dp(22)));
        TextView scanStatus = makeText("Scanning folder contents...", 13,
            R.color.secondary_text);
        LinearLayout.LayoutParams scanStatusParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        );
        scanStatusParams.setMargins(dp(10), 0, 0, 0);
        scanRow.addView(scanStatus, scanStatusParams);
        content.addView(scanRow);
        ProgressBar progress = new ProgressBar(this);
        progress.setIndeterminate(true);
        progress.setIndeterminateTintList(
            ColorStateList.valueOf(getColor(R.color.rusty_orange))
        );
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(4)
        );
        progressParams.setMargins(0, dp(6), 0, dp(10));
        content.addView(progress, progressParams);

        AtomicBoolean cancelled = new AtomicBoolean();
        AlertDialog dialog = dialogBuilder()
            .setTitle("Folder details")
            .setView(content)
            .setNegativeButton("Cancel scan", null)
            .setPositiveButton("Close", null)
            .create();
        dialog.setOnDismissListener(ignored -> cancelled.set(true));
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(view -> {
            cancelled.set(true);
            scanStatus.setText("Stopping scan...");
            view.setEnabled(false);
        });

        directoryExecutor.execute(() -> {
            ArrayDeque<File> pending = new ArrayDeque<>();
            pending.add(new File(entry.documentId));
            Set<String> visited = new HashSet<>();
            long[] totalBytes = { 0 };
            int[] counts = { 0, 0, 0, 0 };
            long[] lastUpdate = { 0 };
            while (!pending.isEmpty() && !cancelled.get()) {
                File directory = pending.removeLast();
                String path;
                try {
                    path = directory.getCanonicalPath();
                } catch (IOException | SecurityException exception) {
                    counts[3]++;
                    continue;
                }
                boolean isDirectory;
                try {
                    isDirectory = directory.isDirectory();
                } catch (SecurityException exception) {
                    counts[3]++;
                    continue;
                }
                if (!visited.add(path) || !isDirectory) {
                    continue;
                }
                File[] children;
                try {
                    children = directory.listFiles();
                } catch (SecurityException exception) {
                    children = null;
                }
                if (children == null) {
                    counts[3]++;
                    continue;
                }
                counts[0]++;
                for (File child : children) {
                    if (cancelled.get()) {
                        break;
                    }
                    boolean childIsDirectory;
                    boolean isFile;
                    try {
                        childIsDirectory = child.isDirectory();
                        isFile = !childIsDirectory && child.isFile();
                    } catch (SecurityException exception) {
                        counts[3]++;
                        continue;
                    }
                    if (childIsDirectory) {
                        pending.addLast(child);
                    } else if (isFile) {
                        counts[1]++;
                        long length = child.length();
                        totalBytes[0] = Long.MAX_VALUE - totalBytes[0] < length
                            ? Long.MAX_VALUE : totalBytes[0] + length;
                    }
                }
                long now = android.os.SystemClock.elapsedRealtime();
                if (now - lastUpdate[0] >= 300) {
                    lastUpdate[0] = now;
                    int folders = counts[0];
                    int files = counts[1];
                    long bytes = totalBytes[0];
                    runOnUiThread(() -> {
                        if (dialog.isShowing() && !cancelled.get()) {
                            scanStatus.setText("Reading... " + folders + " folders · "
                                + files + " files · " + formatSize(bytes));
                        }
                    });
                }
            }
            boolean wasCancelled = cancelled.get();
            int folders = counts[0];
            int files = counts[1];
            int inaccessible = counts[3];
            long bytes = totalBytes[0];
            runOnUiThread(() -> {
                if (!dialog.isShowing() || isFinishing() || isDestroyed()) {
                    return;
                }
                progress.setVisibility(View.GONE);
                scanIcon.setImageResource(wasCancelled
                    ? R.drawable.action_cancel : R.drawable.action_use_folder);
                scanIcon.setContentDescription(wasCancelled
                    ? "Folder scan cancelled" : "Folder scan complete");
                scanStatus.setText(wasCancelled
                    ? "Scan cancelled · partial totals" : "Scan complete");
                addPanelDivider(content);
                addDetailsValueRow(content, "Folders", String.valueOf(folders));
                addDetailsValueRow(content, "Files", String.valueOf(files));
                addDetailsValueRow(content, "Total size", formatSize(bytes));
                if (inaccessible > 0) {
                    addDetailsValueRow(content, "Unreadable",
                        inaccessible + " folders skipped");
                }
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setVisibility(View.GONE);
            });
        });
    }

    private void openContainingFolder(Entry entry) {
        File parent = new File(entry.documentId).getParentFile();
        if (parent == null || !parent.isDirectory() || !parent.canRead()) {
            showError("Could not open the file's containing folder",
                new IOException(entry.documentId));
            return;
        }
        homeCategoryNavigation = false;
        globalSearchActive = false;
        BrowserTab tab = activeTab();
        tab.parents.clear();
        tab.folder = new Folder(parent.getAbsolutePath(), parent.getName());
        selectedDocumentIds.clear();
        pendingSelectedPath = entry.documentId;
        categoryFilter = "all";
        searchField.setText("");
        showPage("storage");
    }

    private void showEntryActions(Entry entry) {
        boolean apk = "apk".equalsIgnoreCase(extension(entry.name));
        List<String> actions = new ArrayList<>();
        actions.add(entry.isDirectory() ? "Open folder" : "Open");
        if (apk) {
            actions.add("Install APK");
        } else if (isArchive(entry)) {
            actions.add("Extract here");
            actions.add("Extract to " + archiveStem(new File(entry.documentId)));
            actions.add("Choose extraction folder");
        } else if (!entry.isDirectory()) {
            actions.add("Open with");
        }
        if (!entry.isDirectory()) {
            actions.add("Share");
            actions.add(isFileBookmarked(new File(entry.documentId))
                ? "Remove file bookmark" : "Bookmark file");
            actions.add("Show in folder");
        } else {
            try {
                actions.add(isFolderBookmarked(new File(entry.documentId))
                    ? "Remove folder bookmark" : "Bookmark folder");
            } catch (IOException exception) {
                showError("Could not check this folder bookmark", exception);
                return;
            }
        }
        actions.add("Copy to folder");
        actions.add("Move to folder");
        actions.add("Copy path");
        actions.add("Compress as ZIP");
        actions.add("Select");
        actions.add("Details");
        actions.add("Rename");
        actions.add("Delete");

        showMenuDialog(entry.name, actions.toArray(new String[0]), -1, choice -> {
                String action = actions.get(choice);
                if ("Open folder".equals(action) || "Open".equals(action)) {
                    openEntry(entry);
                } else if ("Install APK".equals(action)) {
                    installApk(new File(entry.documentId));
                } else if ("Extract here".equals(action)) {
                    extractArchiveTo(entry, new File(entry.documentId).getParentFile());
                } else if (action.startsWith("Extract to ")) {
                    extractArchiveTo(entry, archiveDestination(entry));
                } else if ("Choose extraction folder".equals(action)) {
                    chooseExtractionFolder(entry);
                } else if ("Open with".equals(action)) {
                    openWith(entry);
                } else if ("Share".equals(action)) {
                    shareEntry(entry);
                } else if ("Show in folder".equals(action)) {
                    openContainingFolder(entry);
                } else if ("Bookmark file".equals(action)
                    || "Remove file bookmark".equals(action)) {
                    toggleFileBookmark(new File(entry.documentId));
                } else if ("Bookmark folder".equals(action)
                    || "Remove folder bookmark".equals(action)) {
                    toggleFolderBookmark(new File(entry.documentId));
                } else if ("Copy to folder".equals(action)) {
                    showFolderPicker(new File(activeTab().folder.path),
                        folder -> transferEntriesToFolder(
                            java.util.Collections.singletonList(entry), folder, false));
                } else if ("Move to folder".equals(action)) {
                    showFolderPicker(new File(activeTab().folder.path),
                        folder -> transferEntriesToFolder(
                            java.util.Collections.singletonList(entry), folder, true));
                } else if ("Copy path".equals(action)) {
                    copyPath(entry);
                } else if ("Compress as ZIP".equals(action)) {
                    compressEntries(java.util.Collections.singletonList(entry));
                } else if ("Select".equals(action)) {
                    toggleSelection(entry);
                } else if ("Details".equals(action)) {
                    showEntryDetails(entry);
                } else if ("Rename".equals(action)) {
                    rename(entry);
                } else if ("Delete".equals(action)) {
                    confirmDelete(entry);
                }
            }, true, false);
    }

    private void openEntry(Entry entry) {
        if (entry.isDirectory()) {
            homeCategoryNavigation = false;
            selectedDocumentIds.clear();
            activeTab().parents.addLast(activeTab().folder);
            activeTab().folder = new Folder(entry.documentId, entry.name);
            searchField.setText("");
            refresh();
        } else {
            previewEntry(entry);
        }
    }

    private void copyPath(Entry entry) {
        android.content.ClipboardManager manager =
            (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        manager.setPrimaryClip(ClipData.newPlainText("File path", entry.documentId));
        Toast.makeText(this, "Path copied", Toast.LENGTH_SHORT).show();
    }

    private String archiveStem(File archive) {
        String name = archive.getName();
        String lower = name.toLowerCase(Locale.ROOT);
        int partMarker = lower.lastIndexOf(".part");
        if (partMarker > 0 && lower.endsWith(".rar")
            && lower.substring(partMarker + 5, lower.length() - 4).matches("\\d+")) {
            return name.substring(0, partMarker);
        }
        int extensionSeparator = lower.lastIndexOf('.');
        if (extensionSeparator > 0
            && lower.substring(extensionSeparator).matches("\\.r\\d{2,}")) {
            return name.substring(0, extensionSeparator);
        }
        String[] suffixes = {
            ".zip.001", ".7z.001", ".tar.bz2", ".tar.zst",
            ".tar.gz", ".tar.xz", ".part1.rar", ".tbz2", ".tbz",
            ".tgz", ".txz", ".tzst", ".cbz", ".cbr", ".cb7", ".cbt",
            ".nupkg", ".snupkg", ".vsix", ".rar", ".7z", ".zip",
            ".iso", ".bz2", ".zst", ".xz", ".gz", ".tar",
        };
        for (String suffix : suffixes) {
            if (lower.endsWith(suffix)) {
                return name.substring(0, name.length() - suffix.length());
            }
        }
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    private File archiveDestination(Entry entry) {
        File archive = new File(entry.documentId);
        File parent = archive.getParentFile();
        return new File(parent, archiveStem(archive));
    }

    private void extractArchiveTo(Entry entry, File destination) {
        if (destination == null) {
            showError("Could not resolve the extraction folder", new IOException(entry.documentId));
            return;
        }
        if ("zip".equalsIgnoreCase(extension(entry.name))) {
            extractZipArchive(entry, destination.getAbsolutePath());
            return;
        }
        extractNativeArchive(entry, destination);
    }

    private void extractNativeArchive(Entry entry, File destination) {
        if (destination.getPath().trim().isEmpty()) {
            showError("Choose an extraction destination", new IllegalArgumentException());
            return;
        }
        if (archiveExtractionInProgress) {
            Toast.makeText(this, "An archive extraction is already running.",
                Toast.LENGTH_SHORT).show();
            return;
        }
        archiveExtractionInProgress = true;
        AtomicBoolean cancelled = new AtomicBoolean();
        archiveCancelled = cancelled;
        status.setText("Extracting " + entry.name + "...");
        showExtractionProgress(entry);
        fileExecutor.execute(() -> {
            long[] lastUiUpdate = { 0 };
            try {
                org.json.JSONObject stats = NativeArchive.extract(
                    entry.documentId,
                    destination.getAbsolutePath(),
                    (done, total, current) -> {
                        long now = android.os.SystemClock.elapsedRealtime();
                        if (now - lastUiUpdate[0] < 150 && done < total) {
                            return;
                        }
                        lastUiUpdate[0] = now;
                        int percent = total <= 0 ? 0
                            : (int) Math.min(100, done * 100.0 / total);
                        runOnUiThread(() -> {
                            if (archiveCancelled != cancelled
                                || archiveProgressDialog == null
                                || !archiveProgressDialog.isShowing()) {
                                return;
                            }
                            archiveProgressBar.setIndeterminate(total <= 0);
                            archiveProgressLabel.setText("Extracting " + current
                                + (total <= 0 ? "" : " - " + percent + "%"));
                            archiveProgressBar.setProgress(percent);
                        });
                    },
                    cancelled
                );
                runOnUiThread(() -> {
                    archiveExtractionInProgress = false;
                    if (archiveCancelled == cancelled) {
                        archiveCancelled = null;
                    }
                    dismissExtractionProgress();
                    status.setText("Extracted to " + destination.getAbsolutePath());
                    Toast.makeText(this,
                        "Extracted " + stats.optLong("files") + " files",
                        Toast.LENGTH_SHORT).show();
                    if ("storage".equals(currentPage)) {
                        refresh();
                    }
                });
            } catch (IOException exception) {
                finishNativeExtractionFailure(cancelled, exception);
            } catch (UnsatisfiedLinkError error) {
                finishNativeExtractionFailure(cancelled,
                    new IOException("Native archive engine is unavailable", error));
            }
        });
    }

    private void finishNativeExtractionFailure(
        AtomicBoolean cancelled,
        Exception exception
    ) {
        runOnUiThread(() -> {
            archiveExtractionInProgress = false;
            boolean wasCancelled = cancelled.get();
            if (archiveCancelled == cancelled) {
                archiveCancelled = null;
            }
            dismissExtractionProgress();
            if (wasCancelled) {
                Toast.makeText(this,
                    "Extraction cancelled; completed files may remain.",
                    Toast.LENGTH_LONG).show();
            } else {
                showError(
                    "Could not extract this archive; earlier files may remain",
                    exception
                );
            }
        });
    }

    private void chooseExtractionFolder(Entry entry) {
        File parent = new File(entry.documentId).getParentFile();
        File start = parent == null ? Environment.getExternalStorageDirectory() : parent;
        showFolderPicker(start, folder -> extractArchiveTo(entry, folder));
    }

    private void showFolderPicker(File folder, java.util.function.Consumer<File> onSelected) {
        if (!folder.isDirectory() || !folder.canRead()) {
            showError("This folder cannot be opened", new IOException(folder.getAbsolutePath()));
            return;
        }
        File[] children = folder.listFiles(File::isDirectory);
        if (children == null) {
            showError("Could not read this folder", new IOException(folder.getAbsolutePath()));
            return;
        }
        java.util.Arrays.sort(children,
            (left, right) -> left.getName().compareToIgnoreCase(right.getName()));
        List<File> folders = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (File child : children) {
            if (child.canRead()) {
                folders.add(child);
                labels.add(child.getName());
            }
        }
        AlertDialog dialog = createMenuDialog(
            "Choose folder",
            folder.getAbsolutePath(),
            labels.toArray(new String[0]),
            -1,
            choice -> showFolderPicker(folders.get(choice), onSelected),
            R.drawable.folder_icon,
            true,
            false
        );
        dialog.setButton(AlertDialog.BUTTON_NEGATIVE, "Cancel",
            (popup, choice) -> {});
        dialog.setButton(AlertDialog.BUTTON_POSITIVE, "Use this folder",
            (popup, choice) -> onSelected.accept(folder));
        File parent = folder.getParentFile();
        boolean canGoUp = parent != null && isInSharedStorage(parent);
        if (canGoUp) {
            dialog.setButton(AlertDialog.BUTTON_NEUTRAL, "Up", (popup, choice) ->
                showFolderPicker(parent, onSelected));
        }
        dialog.show();
        if (canGoUp) {
            setDialogButtonIcon(dialog.getButton(AlertDialog.BUTTON_NEUTRAL),
                R.drawable.action_folder_up);
        }
        setDialogButtonIcon(dialog.getButton(AlertDialog.BUTTON_NEGATIVE),
            R.drawable.action_cancel);
        setDialogButtonIcon(dialog.getButton(AlertDialog.BUTTON_POSITIVE),
            R.drawable.action_use_folder);
    }

    private void setDialogButtonIcon(Button button, int iconResource) {
        Drawable icon = getDrawable(iconResource).mutate();
        icon.setBounds(0, 0, dp(18), dp(18));
        button.setCompoundDrawablePadding(dp(6));
        button.setCompoundDrawablesRelative(icon, null, null, null);
    }

    private boolean isInSharedStorage(File folder) {
        try {
            String path = folder.getCanonicalPath() + File.separator;
            File primary = Environment.getExternalStorageDirectory();
            List<File> roots = new ArrayList<>();
            roots.add(primary);
            roots.addAll(removableStorageRoots(primary));
            for (File root : roots) {
                String rootPath = root.getCanonicalPath() + File.separator;
                if (path.startsWith(rootPath)) {
                    return true;
                }
            }
            return false;
        } catch (IOException exception) {
            return false;
        }
    }

    private void transferEntriesToFolder(
        List<Entry> sources,
        File destination,
        boolean move
    ) {
        if (sources.isEmpty()) {
            return;
        }
        if (!destination.isDirectory() || !destination.canWrite()) {
            showError("This destination folder is not writable",
                new IOException(destination.getAbsolutePath()));
            return;
        }
        boolean hasConflicts = false;
        for (Entry entry : sources) {
            if (new File(destination, entry.name).exists()) {
                hasConflicts = true;
                break;
            }
        }
        if (hasConflicts) {
            AlertDialog dialog = createMenuDialog(
                "Some items already exist",
                null,
                new String[] { "Keep both", "Replace existing", "Skip existing" },
                -1,
                choice -> transferEntriesToFolder(
                    sources, destination, move, CollisionChoice.values()[choice])
            );
            dialog.setButton(AlertDialog.BUTTON_NEGATIVE, "Cancel",
                (popup, choice) -> {});
            dialog.show();
        } else {
            transferEntriesToFolder(sources, destination, move, CollisionChoice.KEEP_BOTH);
        }
    }

    private void transferEntriesToFolder(
        List<Entry> sources,
        File destination,
        boolean move,
        CollisionChoice collisionChoice
    ) {
        status.setText((move ? "Moving " : "Copying ") + sources.size() + " items...");
        fileExecutor.execute(() -> {
            try {
                int transferred = 0;
                for (Entry entry : sources) {
                    File source = new File(entry.documentId);
                    if (isSameOrChild(destination, source)) {
                        throw new IOException("A folder cannot be copied into itself");
                    }
                    File target = new File(destination, entry.name);
                    if (target.exists()) {
                        if (collisionChoice == CollisionChoice.SKIP) {
                            continue;
                        }
                        if (collisionChoice == CollisionChoice.REPLACE) {
                            deleteRecursively(target);
                        } else {
                            target = uniqueSibling(target);
                        }
                    }
                    if (move && !source.renameTo(target)) {
                        copyPath(source, target);
                        deleteRecursively(source);
                    } else if (!move) {
                        copyPath(source, target);
                    }
                    transferred++;
                }
                int resultCount = transferred;
                runOnUiThread(() -> {
                    status.setText((move ? "Moved " : "Copied ") + resultCount + " items");
                    Toast.makeText(this, (move ? "Moved " : "Copied ")
                        + resultCount + " items", Toast.LENGTH_SHORT).show();
                    if ("storage".equals(currentPage)) {
                        refresh();
                    }
                });
            } catch (Exception exception) {
                runOnUiThread(() -> showError(
                    "File transfer stopped; completed items remain in place",
                    exception
                ));
            }
        });
    }

    private void createFolder() {
        if (!hasStorageAccess() || tabs.isEmpty()) {
            requestStorageAccess();
            return;
        }
        EditText name = nameInput("");
        dialogBuilder()
            .setTitle("New folder")
            .setView(name)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Create", (dialog, choice) -> {
                String folderName = name.getText().toString().trim();
                if (folderName.isEmpty()) {
                    status.setText("Folder name cannot be empty");
                    return;
                }
                try {
                    File parent = new File(activeTab().folder.path);
                    File created = childFile(parent, folderName);
                    if (!created.mkdir()) {
                        throw new IOException("Could not create " + folderName);
                    }
                    refresh();
                } catch (Exception exception) {
                    showError("Could not create the folder", exception);
                }
            })
            .show();
    }

    private void rename(Entry entry) {
        EditText name = nameInput(entry.name);
        dialogBuilder()
            .setTitle("Rename")
            .setView(name)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (dialog, choice) -> {
                String newName = name.getText().toString().trim();
                if (newName.isEmpty()) {
                    status.setText("Name cannot be empty");
                    return;
                }
                try {
                    File source = new File(entry.documentId);
                    File destination = childFile(source.getParentFile(), newName);
                    if (destination.exists()) {
                        throw new IOException("An item named " + newName + " already exists");
                    }
                    if (!source.renameTo(destination)) {
                        throw new IOException("Android could not rename this item");
                    }
                    refresh();
                } catch (Exception exception) {
                    showError("Could not rename the item", exception);
                }
            })
            .show();
    }

    private void confirmDelete(Entry entry) {
        dialogBuilder()
            .setTitle("Delete " + entry.name + "?")
            .setMessage("This removes the item from the selected storage.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete", (dialog, choice) -> {
                status.setText("Deleting...");
                fileExecutor.execute(() -> {
                    try {
                        deleteRecursively(new File(entry.documentId));
                        runOnUiThread(this::refresh);
                    } catch (Exception exception) {
                        runOnUiThread(() -> showError("Could not delete the item", exception));
                    }
                });
            })
            .show();
    }

    private File childFile(File parent, String name) throws IOException {
        if (name.isEmpty() || ".".equals(name) || "..".equals(name)
            || name.contains("/") || name.contains("\\")
            || name.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Enter a valid file name");
        }
        File canonicalParent = parent.getCanonicalFile();
        File child = new File(canonicalParent, name).getCanonicalFile();
        if (!canonicalParent.equals(child.getParentFile())) {
            throw new IllegalArgumentException("The name must stay inside this folder");
        }
        return child;
    }

    private EditText nameInput(String initialValue) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(initialValue);
        input.setSelectAllOnFocus(true);
        return input;
    }

    private void showError(String message, Exception exception) {
        String detail = exception.getMessage();
        status.setText(detail == null ? message : message + ": " + detail);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onBackPressed() {
        if ("disk-map".equals(currentPage)) {
            if (isAtStorageMapRoot()) {
                showPage("home");
            } else {
                goToStorageMapParent();
            }
            return;
        }
        if ("bookmarks".equals(currentPage) || "bookmarked-files".equals(currentPage)
            || "original-credits".equals(currentPage)
            || "android-port-credits".equals(currentPage)) {
            showPage("settings");
            return;
        }
        if ("archive".equals(currentPage)) {
            if (!archivePrefix.isEmpty()) {
                String withoutSlash = archivePrefix.substring(0, archivePrefix.length() - 1);
                int parentSlash = withoutSlash.lastIndexOf('/');
                archivePrefix = parentSlash < 0 ? "" : withoutSlash.substring(0, parentSlash + 1);
                showPage("archive");
            } else {
                showPage("storage");
            }
            return;
        }
        if ("storage".equals(currentPage) && !tabs.isEmpty()) {
            BrowserTab tab = activeTab();
            if (!tab.parents.isEmpty()) {
                tab.folder = tab.parents.removeLast();
                selectedDocumentIds.clear();
                searchField.setText("");
                refresh();
                return;
            }
            if (!isAtInternalStorageRoot(tab.folder)) {
                navigateToInternalRoot();
                return;
            }
        }
        if (!"home".equals(currentPage)) {
            showPage("home");
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        directoryLoadGeneration++;
        directoryExecutor.shutdownNow();
        if (storageMapCancelled != null) {
            storageMapCancelled.set(true);
        }
        storageMapExecutor.shutdownNow();
        if (archiveCancelled != null) {
            archiveCancelled.set(true);
        }
        dismissExtractionProgress();
        fileExecutor.shutdown();
        imageExecutor.shutdownNow();
        super.onDestroy();
    }

    private static final class PdfPageResult {
        final int pageCount;
        final Bitmap bitmap;

        PdfPageResult(int pageCount, Bitmap bitmap) {
            this.pageCount = pageCount;
            this.bitmap = bitmap;
        }
    }

    private static final class ImagePreviewResult {
        final Bitmap bitmap;
        final int width;
        final int height;

        ImagePreviewResult(Bitmap bitmap, int width, int height) {
            this.bitmap = bitmap;
            this.width = width;
            this.height = height;
        }
    }

    private static final class TextEncoding {
        final Charset charset;
        final byte[] byteOrderMark;

        TextEncoding(Charset charset, byte[] byteOrderMark) {
            this.charset = charset;
            this.byteOrderMark = byteOrderMark;
        }
    }

    private static final class ImageViewerState {
        AlertDialog dialog;
        List<Entry> imageEntries;
        Entry entry;
        ImagePreviewResult preview;
        int imageIndex;
        int pendingPreviewRequest;
        Future<?> pendingImageLoad;
        ImageView fileIcon;
        TextView name;
        TextView summary;
        ImageView image;
        LinearLayout chips;
        TextView path;
        ImageView headerShare;
        ImageView bookmarkButton;
        ImageView detailsButton;
        ImageView moreButton;
        ImageView footerEdit;
        ImageView footerShare;
        ImageView previousImage;
        ImageView nextImage;
    }

    private static final class Folder {
        final String path;
        final String name;

        Folder(String path, String name) {
            this.path = path;
            this.name = name;
        }
    }

    private static final class BrowserTab {
        final ArrayDeque<Folder> parents = new ArrayDeque<>();
        Folder folder;

        BrowserTab(Folder folder) {
            this.folder = folder;
            File root = Environment.getExternalStorageDirectory();
            String rootPath = root.getAbsolutePath();
            String folderPath = new File(folder.path).getAbsolutePath();
            if (!folderPath.startsWith(rootPath + File.separator)) {
                return;
            }
            List<Folder> ancestors = new ArrayList<>();
            File ancestor = new File(folderPath).getParentFile();
            while (ancestor != null) {
                String path = ancestor.getAbsolutePath();
                ancestors.add(new Folder(path, ancestor.getName()));
                if (path.equals(rootPath)) {
                    break;
                }
                ancestor = ancestor.getParentFile();
            }
            for (int i = ancestors.size() - 1; i >= 0; i--) {
                parents.addLast(ancestors.get(i));
            }
        }
    }

    private static final class ClipboardEntry {
        final String documentId;
        final String name;
        final String mimeType;
        final String sourceParentId;

        ClipboardEntry(String documentId, String name, String mimeType, String sourceParentId) {
            this.documentId = documentId;
            this.name = name;
            this.mimeType = mimeType;
            this.sourceParentId = sourceParentId;
        }
    }

    private static final class Entry {
        final String documentId;
        final String name;
        final String mimeType;
        final long size;
        final long modified;

        Entry(String documentId, String name, String mimeType, long size, long modified) {
            this.documentId = documentId;
            this.name = name == null ? "" : name;
            this.mimeType = mimeType;
            this.size = size;
            this.modified = modified;
        }

        boolean isDirectory() {
            return DIRECTORY_MIME_TYPE.equals(mimeType);
        }
    }

    private static final class EntryRowHolder {
        final LinearLayout row;
        final ImageView icon;
        final TextView name;
        final TextView subtitle;
        final boolean grid;

        EntryRowHolder(
            LinearLayout row,
            ImageView icon,
            TextView name,
            TextView subtitle,
            boolean grid
        ) {
            this.row = row;
            this.icon = icon;
            this.name = name;
            this.subtitle = subtitle;
            this.grid = grid;
        }
    }

    private final class EntryAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return visibleEntries.size();
        }

        @Override
        public Entry getItem(int position) {
            return visibleEntries.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            return createEntryView(
                getItem(position),
                parent instanceof GridView,
                convertView
            );
        }
    }

    private enum ViewMode {
        LIST("list"),
        DETAILS("details"),
        GRID("grid");

        final String label;

        ViewMode(String label) {
            this.label = label;
        }
    }

    private enum SortMode {
        NAME("Name"),
        TYPE("Type"),
        NEWEST("Newest"),
        OLDEST("Oldest"),
        LARGEST("Largest");

        final String label;

        SortMode(String label) {
            this.label = label;
        }
    }
}
