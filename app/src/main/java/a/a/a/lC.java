package a.a.a;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

public class lC {
    public static DB a;

    public static ArrayList<HashMap<String, Object>> a() {
        ArrayList<HashMap<String, Object>> arrayList = new ArrayList<>();
        File root = new File(wq.n());
        collectProjects(root, "", arrayList);
        return arrayList;
    }

    /**
     * Lists the immediate children (folders + projects) of the given folder.
     * An empty/null folder lists the root projects directory.
     * Folder items contain a boolean "is_folder" = true and "my_ws_name" = folder name.
     */
    public static ArrayList<HashMap<String, Object>> a(String folder) {
        ArrayList<HashMap<String, Object>> arrayList = new ArrayList<>();
        File dir = new File(wq.n(), (folder == null ? "" : folder));
        File[] listFiles = dir.listFiles();
        if (listFiles == null) {
            return arrayList;
        }
        oB oBVar = new oB();
        for (File file : listFiles) {
            try {
                if (!file.isDirectory()) {
                    continue;
                }
                File projectFile = new File(file, "project");
                if (projectFile.exists()) {
                    String path = projectFile.getAbsolutePath();
                    HashMap<String, Object> a = JsonMapUtils.a(oBVar.a(oBVar.h(path)));
                    String expected = (folder == null || folder.isEmpty())
                            ? file.getName()
                            : folder + "/" + file.getName();
                    if (MapUtils.c(a, "sc_id").equals(expected)) {
                        arrayList.add(a);
                    } else {
                        a.put("sc_id", expected);
                        b(expected, a);
                        arrayList.add(a);
                    }
                } else {
                    HashMap<String, Object> folderMap = new HashMap<>();
                    folderMap.put("is_folder", true);
                    folderMap.put("sc_id", (folder == null || folder.isEmpty())
                            ? file.getName()
                            : folder + "/" + file.getName());
                    folderMap.put("my_ws_name", file.getName());
                    arrayList.add(folderMap);
                }
            } catch (Throwable e) {
                Log.e("ERROR", e.getMessage(), e);
            }
        }
        return arrayList;
    }

    private static void collectProjects(File dir, String prefix, ArrayList<HashMap<String, Object>> out) {
        File[] listFiles = dir.listFiles();
        if (listFiles == null) {
            return;
        }
        oB oBVar = new oB();
        for (File file : listFiles) {
            try {
                if (!file.isDirectory()) {
                    continue;
                }
                File projectFile = new File(file, "project");
                if (projectFile.exists()) {
                    String path = projectFile.getAbsolutePath();
                    HashMap<String, Object> a = JsonMapUtils.a(oBVar.a(oBVar.h(path)));
                    String expected = prefix.isEmpty() ? file.getName() : prefix + "/" + file.getName();
                    if (MapUtils.c(a, "sc_id").equals(expected)) {
                        out.add(a);
                    } else {
                        a.put("sc_id", expected);
                        b(expected, a);
                        out.add(a);
                    }
                } else {
                    collectProjects(file, prefix.isEmpty() ? file.getName() : prefix + "/" + file.getName(), out);
                }
            } catch (Throwable e) {
                Log.e("ERROR", e.getMessage(), e);
            }
        }
    }

    public static HashMap<String, Object> a(String str) {
        for (HashMap<String, Object> stringObjectHashMap : a()) {
            if (MapUtils.c(stringObjectHashMap, "my_sc_pkg_name").equals(str) && MapUtils.b(stringObjectHashMap, "proj_type") == 1) {
                return stringObjectHashMap;
            }
        }
        return null;
    }

    public static void a(Context context, String str) {
        File file = new File(wq.c(str));
        if (file.exists()) {
            oB oBVar = new oB();
            oBVar.a(file);
            oBVar.b(wq.d(str));
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(wq.g());
            stringBuilder.append(File.separator);
            stringBuilder.append(str);
            oBVar.b(stringBuilder.toString());
            stringBuilder = new StringBuilder();
            stringBuilder.append(wq.t());
            stringBuilder.append(File.separator);
            stringBuilder.append(str);
            oBVar.b(stringBuilder.toString());
            stringBuilder = new StringBuilder();
            stringBuilder.append(wq.d());
            stringBuilder.append(File.separator);
            stringBuilder.append(str);
            oBVar.b(stringBuilder.toString());
            stringBuilder = new StringBuilder();
            stringBuilder.append(wq.e());
            stringBuilder.append(File.separator);
            stringBuilder.append(str);
            oBVar.b(stringBuilder.toString());
            oBVar.b(wq.b(str));
            oBVar.b(wq.a(str));
            String safe = sanitizeDbName(str);
            stringBuilder = new StringBuilder();
            stringBuilder.append("D01_");
            stringBuilder.append(safe);
            new DB(context, stringBuilder.toString()).a();
            stringBuilder = new StringBuilder();
            stringBuilder.append("D02_");
            stringBuilder.append(safe);
            new DB(context, stringBuilder.toString()).a();
            stringBuilder = new StringBuilder();
            stringBuilder.append("D03_");
            stringBuilder.append(safe);
            new DB(context, stringBuilder.toString()).a();
            stringBuilder = new StringBuilder();
            stringBuilder.append("D04_");
            stringBuilder.append(safe);
            new DB(context, stringBuilder.toString()).a();
        }
    }

    private static String sanitizeDbName(String scId) {
        if (scId == null) return "";
        return scId.replace("/", "_").replace(File.separator, "_");
    }

    public static void a(Context context, boolean z) {
        if (a == null) {
            a = new DB(context, "P15");
        }
    }

    public static void a(String str, HashMap<String, Object> hashMap) {
        File base = new File(wq.n());
        if (!base.exists()) {
            base.mkdirs();
        }
        File projectDir = new File(wq.c(str));
        if (!projectDir.exists()) {
            projectDir.mkdirs();
        }
        String path = projectDir.getAbsolutePath() + File.separator + "project";
        String a = JsonMapUtils.a(hashMap);
        oB oBVar = new oB();
        try {
            oBVar.a(path, oBVar.d(a));
        } catch (Throwable e) {
            Log.e("ERROR", e.getMessage(), e);
        }
    }

    public static String b() {
        int parseInt = Integer.parseInt("600") + 1;
        for (HashMap<String, Object> stringObjectHashMap : a()) {
            String scId = MapUtils.c(stringObjectHashMap, "sc_id");
            int slash = scId.lastIndexOf('/');
            String leaf = slash >= 0 ? scId.substring(slash + 1) : scId;
            try {
                parseInt = Math.max(parseInt, Integer.parseInt(leaf) + 1);
            } catch (NumberFormatException ignored) {
            }
        }
        return String.valueOf(parseInt);
    }

    public static HashMap<String, Object> b(String str) {
        Throwable e;
        oB oBVar = new oB();
        HashMap<String, Object> hashMap = null;
        try {
            String c = wq.c(str);
            if (!new File(c).exists()) {
                return null;
            }
            String path = c + File.separator + "project";
            HashMap<String, Object> a = JsonMapUtils.a(oBVar.a(oBVar.h(path)));
            try {
                return !MapUtils.c(a, "sc_id").equals(str) ? null : a;
            } catch (Exception e2) {
                e = e2;
                hashMap = a;
                Log.e("ERROR", e.getMessage(), e);
                return hashMap;
            }
        } catch (Exception e3) {
            e = e3;
            Log.e("ERROR", e.getMessage(), e);
            return hashMap;
        }
    }

    public static void b(String str, HashMap<String, Object> hashMap) {
        File file = new File(wq.c(str));
        if (file.exists()) {
            String path = file + File.separator + "project";
            oB fileUtil = new oB();
            try {
                HashMap<String, Object> a = JsonMapUtils.a(fileUtil.a(fileUtil.h(path)));
                if (MapUtils.c(a, "sc_id").equals(str)) {
                    if (hashMap.containsKey("isIconAdaptive")) {
                        a.put("isIconAdaptive", hashMap.get("isIconAdaptive"));
                    }
                    if (hashMap.containsKey("custom_icon")) {
                        a.put("custom_icon", hashMap.get("custom_icon"));
                    }
                    a.put("my_sc_pkg_name", hashMap.get("my_sc_pkg_name"));
                    a.put("my_ws_name", hashMap.get("my_ws_name"));
                    a.put("my_app_name", hashMap.get("my_app_name"));
                    a.put("sc_ver_code", hashMap.get("sc_ver_code"));
                    a.put("sc_ver_name", hashMap.get("sc_ver_name"));
                    a.put("sketchware_ver", hashMap.get("sketchware_ver"));
                    a.put("color_accent", hashMap.get("color_accent"));
                    a.put("color_primary", hashMap.get("color_primary"));
                    a.put("color_primary_dark", hashMap.get("color_primary_dark"));
                    a.put("color_control_highlight", hashMap.get("color_control_highlight"));
                    a.put("color_control_normal", hashMap.get("color_control_normal"));
                    fileUtil.a(path, fileUtil.d(JsonMapUtils.a(a)));
                }
            } catch (Throwable e) {
                Log.e("DEBUG", e.getMessage(), e);
            }
        }
    }

    public static String c() {
        ArrayList<HashMap<String, Object>> var0 = a();
        ArrayList<Integer> projectIndices = new ArrayList<>();

        for (HashMap<String, Object> stringObjectHashMap : var0) {
            String workspaceName = MapUtils.c(stringObjectHashMap, "my_ws_name");
            if (workspaceName.equals("NewProject")) {
                projectIndices.add(1);
            } else if (workspaceName.indexOf("NewProject") == 0) {
                try {
                    projectIndices.add(Integer.parseInt(workspaceName.substring(10)));
                } catch (Exception ignored) {
                }
            }
        }

        projectIndices.sort(new IntegerComparator());
        int var3 = 0;

        for (int nextProjectIndex : projectIndices) {
            int var5 = var3 + 1;
            if (nextProjectIndex == var5) {
                var3 = var5;
            } else {
                if (nextProjectIndex == var3) {
                    continue;
                }
                break;
            }
        }

        if (var3 == 0) {
            return "NewProject";
        } else {
            return "NewProject" + (var3 + 1);
        }
    }

    public static void d() {
        for (String str : a.c().keySet()) {
            a(str, a.g(str));
        }
        a.a();
    }

    private static class IntegerComparator implements Comparator<Integer> {

        @Override
        public int compare(Integer first, Integer second) {
            return first.compareTo(second);
        }
    }
}
