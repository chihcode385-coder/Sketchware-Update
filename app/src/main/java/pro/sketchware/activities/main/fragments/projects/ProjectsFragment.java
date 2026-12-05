package pro.sketchware.activities.main.fragments.projects;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuProvider;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.DiffUtil;

import com.besome.sketch.adapters.ProjectsAdapter;
import com.besome.sketch.design.DesignActivity;
import com.besome.sketch.editor.manage.library.ProjectComparator;
import com.besome.sketch.projects.MyProjectSettingActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.transition.MaterialFadeThrough;
import pro.sketchware.utility.AnalyticsHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import a.a.a.DA;
import a.a.a.DB;
import a.a.a.MapUtils;
import a.a.a.lC;
import dev.chrisbanes.insetter.Insetter;
import mod.hey.studios.project.ProjectTracker;
import mod.hey.studios.project.backup.BackupRestoreManager;
import pro.sketchware.R;
import pro.sketchware.activities.main.activities.MainActivity;
import pro.sketchware.databinding.MyprojectsBinding;
import pro.sketchware.databinding.SortProjectDialogBinding;
import pro.sketchware.databinding.BottomSheetProjectCreateBinding;
import pro.sketchware.utility.SketchwareUtil;
import pro.sketchware.utility.UI;

import android.widget.EditText;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import java.io.File;
import java.util.Comparator;

import a.a.a.wq;

public class ProjectsFragment extends DA {
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final List<HashMap<String, Object>> projectsList = new ArrayList<>();
    private MyprojectsBinding binding;
    private ProjectsAdapter projectsAdapter;
    public final ActivityResultLauncher<Intent> openProjectSettings = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == Activity.RESULT_OK) {
            Intent data = result.getData();
            if (data != null) {
                String sc_id = data.getStringExtra("sc_id");
                if (data.getBooleanExtra("is_new", false)) {
                    toDesignActivity(sc_id);
                    addProject(sc_id);
                } else {
                    updateProject(sc_id);
                }
            }
        }
    });
    private DB preference;
    private SearchView projectsSearchView;
    private MenuProvider menuProvider;
    private int refreshGeneration;
    private String currentFolder = "";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setEnterTransition(new MaterialFadeThrough());
        setReturnTransition(new MaterialFadeThrough());
        setExitTransition(new MaterialFadeThrough());
        setReenterTransition(new MaterialFadeThrough());
    }

    @Override
    public void b(int requestCode) {
    }

    public void toDesignActivity(String sc_id) {
        Intent intent = new Intent(requireContext(), DesignActivity.class);
        ProjectTracker.setScId(sc_id);
        intent.putExtra("sc_id", sc_id);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        requireActivity().startActivity(intent);
    }

    @Override
    public void c(int requestCode) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
        startActivity(intent);
    }

    @Override
    public void d() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).s();
        }
    }

    @Override
    public void e() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).s();
        }
    }

    public void toProjectSettingsActivity() {
        Intent intent = new Intent(getActivity(), MyProjectSettingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (currentFolder != null && !currentFolder.isEmpty()) {
            intent.putExtra("folder", currentFolder);
        }
        openProjectSettings.launch(intent);
    }

    public void restoreProject() {
        new BackupRestoreManager(getActivity(), this).restore();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState) {
        binding = MyprojectsBinding.inflate(inflater, parent, false);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // avoid memory leaks
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        preference = new DB(requireContext(), "project");

        ExtendedFloatingActionButton fab = requireActivity().findViewById(R.id.create_new_project);
        fab.setOnClickListener((v) -> showProjectActionsBottomSheet());
        Insetter.builder().margin(WindowInsetsCompat.Type.navigationBars()).applyToView(fab);

        binding.folderUp.setOnClickListener(v -> navigateUp());
        updateBreadcrumb();

        binding.swipeRefresh.setOnRefreshListener(this::refreshProjectsList);

        projectsAdapter = new ProjectsAdapter(this, projectsList);
        binding.myprojects.setAdapter(projectsAdapter);
        binding.myprojects.setHasFixedSize(true);

        binding.myprojects.post(this::refreshProjectsList); // wait for RecyclerView to be ready
        UI.addSystemWindowInsetToPadding(binding.specialActionContainer, true, false, true, false);
        UI.addSystemWindowInsetToPadding(binding.loadingContainer, true, false, true, true);
        UI.addSystemWindowInsetToPadding(binding.titleContainer, true, false, true, false);
        UI.addSystemWindowInsetToPadding(binding.myprojects, true, false, true, true);

        binding.nestedScroll.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (scrollY > oldScrollY) {
                fab.shrink();
            } else if (scrollY < oldScrollY) {
                fab.extend();
            }
        });

        binding.iconSort.setOnClickListener(v -> showProjectSortingDialog());
        binding.specialAction.getRoot().setOnClickListener(v -> restoreProject());

        menuProvider = new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.projects_fragment_menu, menu);
                projectsSearchView = (SearchView) menu.findItem(R.id.searchProjects).getActionView();
                if (projectsSearchView != null) {
                    projectsSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                        @Override
                        public boolean onQueryTextChange(String s) {
                            projectsAdapter.filterData(s);
                            return false;
                        }

                        @Override
                        public boolean onQueryTextSubmit(String s) {
                            if (s != null && !s.trim().isEmpty()) {
                                AnalyticsHelper.logFeatureSearch(getContext(), s, "projects");
                            }
                            return false;
                        }
                    });
                }
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                return false;
            }
        };

        requireActivity().addMenuProvider(menuProvider);
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (getActivity() == null) return;
        if (hidden) {
            requireActivity().removeMenuProvider(menuProvider);
        } else {
            requireActivity().addMenuProvider(menuProvider);
        }
    }

    public void refreshProjectsList() {
        // Check if the fragment is still attached to the activity
        if (!isAdded()) return;

        // Don't load project list without having permissions
        if (!c()) {
            if (binding.swipeRefresh.isRefreshing()) binding.swipeRefresh.setRefreshing(false);
            ((MainActivity) requireActivity()).s(); // ask for permissions
            return;
        }

        final int generation = ++refreshGeneration;
        List<HashMap<String, Object>> oldProjectsSnapshot = new ArrayList<>(projectsList);
        executorService.execute(() -> {
            List<HashMap<String, Object>> loaded = lC.a(currentFolder);
            List<HashMap<String, Object>> folders = new ArrayList<>();
            List<HashMap<String, Object>> projects = new ArrayList<>();
            for (HashMap<String, Object> item : loaded) {
                if (MapUtils.a(item, "is_folder")) {
                    folders.add(item);
                } else {
                    projects.add(item);
                }
            }
            folders.sort(Comparator.comparing((HashMap<String, Object> o) -> MapUtils.c(o, "my_ws_name").toLowerCase()));
            projects.sort(new ProjectComparator(preference.d("sortBy"), preference.a("pinnedProject", "-1")));
            List<HashMap<String, Object>> loadedProjects = new ArrayList<>(folders);
            loadedProjects.addAll(projects);

            DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new ProjectDiffCallback(oldProjectsSnapshot, loadedProjects));

            Activity activity = getActivity();
            if (activity != null && !activity.isFinishing()) {
                activity.runOnUiThread(() -> {
                    if (binding != null && generation == refreshGeneration) {
                        if (binding.swipeRefresh.isRefreshing()) binding.swipeRefresh.setRefreshing(false);
                        if (binding.loadingContainer.getVisibility() == View.VISIBLE) {
                            binding.loadingContainer.setVisibility(View.GONE);
                            binding.myprojects.setVisibility(View.VISIBLE);
                        }
                        projectsList.clear();
                        projectsList.addAll(loadedProjects);
                        diffResult.dispatchUpdatesTo(projectsAdapter);
                        if (projectsSearchView != null)
                            projectsAdapter.filterData(projectsSearchView.getQuery().toString());
                    }
                });
            }
        });
    }

    private void addProject(String sc_id) {
        executorService.execute(() -> {
            HashMap<String, Object> newProject = lC.b(sc_id);
            if (newProject != null) {
                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing()) {
                    activity.runOnUiThread(() -> {
                        if (binding != null) {
                            projectsList.add(0, newProject);
                            projectsAdapter.notifyDataSetChanged();
                            binding.myprojects.scrollToPosition(0);
                        }
                    });
                }
            }
        });
    }

    private void updateProject(String sc_id) {
        executorService.execute(() -> {
            HashMap<String, Object> updatedProject = lC.b(sc_id);
            if (updatedProject != null) {
                Activity activity = getActivity();
                if (activity != null && !activity.isFinishing()) {
                    activity.runOnUiThread(() -> {
                        int index = IntStream.range(0, projectsList.size())
                                .filter(i -> sc_id.equals(projectsList.get(i).get("sc_id")))
                                .findFirst()
                                .orElse(-1);
                        if (index != -1) {
                            projectsList.set(index, updatedProject);
                            projectsAdapter.notifyDataSetChanged();
                        }
                    });
                }
            }
        });
    }

    private void showProjectSortingDialog() {
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(requireActivity());
        dialog.setTitle(R.string.logic_sort_menu);

        SortProjectDialogBinding dialogBinding = SortProjectDialogBinding.inflate(LayoutInflater.from(requireActivity()));
        RadioButton sortByName = dialogBinding.sortByName;
        RadioButton sortByID = dialogBinding.sortByID;
        RadioButton sortOrderAsc = dialogBinding.sortOrderAsc;
        RadioButton sortOrderDesc = dialogBinding.sortOrderDesc;

        int storedValue = preference.a("sortBy", ProjectComparator.DEFAULT);
        if ((storedValue & ProjectComparator.SORT_BY_NAME) == ProjectComparator.SORT_BY_NAME) {
            sortByName.setChecked(true);
        } else if ((storedValue & ProjectComparator.SORT_BY_ID) == ProjectComparator.SORT_BY_ID) {
            sortByID.setChecked(true);
        }
        if ((storedValue & ProjectComparator.SORT_ORDER_ASCENDING) == ProjectComparator.SORT_ORDER_ASCENDING) {
            sortOrderAsc.setChecked(true);
        } else if ((storedValue & ProjectComparator.SORT_ORDER_DESCENDING) == ProjectComparator.SORT_ORDER_DESCENDING) {
            sortOrderDesc.setChecked(true);
        }

        dialog.setView(dialogBinding.getRoot());
        dialog.setPositiveButton(R.string.common_word_save, (v, which) -> {
            int sortValue = 0;
            if (sortByName.isChecked()) {
                sortValue |= ProjectComparator.SORT_BY_NAME;
            }
            if (sortByID.isChecked()) {
                sortValue |= ProjectComparator.SORT_BY_ID;
            }
            if (sortOrderAsc.isChecked()) {
                sortValue |= ProjectComparator.SORT_ORDER_ASCENDING;
            }
            if (sortOrderDesc.isChecked()) {
                sortValue |= ProjectComparator.SORT_ORDER_DESCENDING;
            }
            preference.a("sortBy", sortValue, true);
            v.dismiss();
            refreshProjectsList();
        });
        dialog.setNegativeButton(R.string.common_word_cancel, null);
        dialog.show();
    }

    public void showProjectActionsBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireActivity());
        BottomSheetProjectCreateBinding sheetBinding = BottomSheetProjectCreateBinding.inflate(LayoutInflater.from(requireActivity()));
        dialog.setContentView(sheetBinding.getRoot());

        sheetBinding.createFolder.setOnClickListener(v -> {
            dialog.dismiss();
            showCreateFolderDialog();
        });

        sheetBinding.createProject.setOnClickListener(v -> {
            dialog.dismiss();
            toProjectSettingsActivity();
        });

        dialog.show();
    }

    private void showCreateFolderDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireActivity());
        builder.setTitle(R.string.projects_dialog_folder_title);

        EditText input = new EditText(requireContext());
        input.setHint(R.string.projects_dialog_folder_hint);
        input.setSingleLine(true);
        builder.setView(input);

        builder.setPositiveButton(R.string.projects_action_create, (v, which) -> {
            String name = input.getText().toString().trim();
            createFolder(name);
        });
        builder.setNegativeButton(R.string.common_word_cancel, null);
        builder.show();
    }

    private void createFolder(String name) {
        if (name.isEmpty() || name.contains("/") || name.contains(File.separator)) {
            SketchwareUtil.toast(getString(R.string.projects_dialog_folder_invalid));
            return;
        }

        File base = new File(wq.n(), currentFolder == null ? "" : currentFolder);
        File folder = new File(base, name);
        if (folder.exists()) {
            SketchwareUtil.toast(getString(R.string.projects_dialog_folder_exists));
            return;
        }

        if (folder.mkdirs()) {
            currentFolder = (currentFolder == null || currentFolder.isEmpty()) ? name : currentFolder + "/" + name;
            updateBreadcrumb();
            binding.myprojects.scrollToPosition(0);
            refreshProjectsList();
        } else {
            SketchwareUtil.toast(getString(R.string.projects_dialog_folder_invalid));
        }
    }

    public void navigateToFolder(String folderPath) {
        currentFolder = folderPath;
        updateBreadcrumb();
        binding.myprojects.scrollToPosition(0);
        refreshProjectsList();
    }

    private void navigateUp() {
        if (currentFolder == null || currentFolder.isEmpty()) {
            return;
        }
        int slash = currentFolder.lastIndexOf('/');
        currentFolder = slash >= 0 ? currentFolder.substring(0, slash) : "";
        updateBreadcrumb();
        refreshProjectsList();
    }

    private void updateBreadcrumb() {
        if (currentFolder == null || currentFolder.isEmpty()) {
            binding.folderPathBar.setVisibility(View.GONE);
        } else {
            binding.folderPathBar.setVisibility(View.VISIBLE);
            binding.folderPathText.setText(currentFolder.replace("/", " / "));
        }
    }

    private static class ProjectDiffCallback extends DiffUtil.Callback {
        private final List<HashMap<String, Object>> oldList;
        private final List<HashMap<String, Object>> newList;

        public ProjectDiffCallback(List<HashMap<String, Object>> oldList, List<HashMap<String, Object>> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() {
            return oldList.size();
        }

        @Override
        public int getNewListSize() {
            return newList.size();
        }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            String oldId = (String) oldList.get(oldItemPosition).get("sc_id");
            String newId = (String) newList.get(newItemPosition).get("sc_id");
            return oldId.equals(newId);
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            HashMap<String, Object> oldItem = oldList.get(oldItemPosition);
            HashMap<String, Object> newItem = newList.get(newItemPosition);
            return oldItem.equals(newItem);
        }
    }
}
