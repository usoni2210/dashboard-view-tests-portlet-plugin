package in.jenkins.plugins.twister.dashboard.portlet;

import edu.hm.hafner.echarts.JacksonFacade;
import edu.hm.hafner.echarts.Palette;
import edu.hm.hafner.echarts.PieChartModel;
import edu.hm.hafner.echarts.PieData;
import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.Extension;
import hudson.model.Descriptor;
import hudson.model.Project;
import hudson.model.Result;
import hudson.model.Run;
import hudson.model.TopLevelItem;
import hudson.plugins.view.dashboard.DashboardPortlet;
import hudson.util.ListBoxModel;
import io.jenkins.plugins.echarts.JenkinsPalette;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.kohsuke.stapler.DataBoundConstructor;

/**
 * Portlet that displays aggregated job statistics (total, success, failed counts)
 * and provides a "Copy to Confluence" button for exporting data.
 */
public class JobStatisticsPortlet extends DashboardPortlet {

  private boolean useCustomColors;
  private String successColorName;
  private String failedColorName;
  private String unstableColorName;

  @DataBoundConstructor
  public JobStatisticsPortlet(String displayName, Boolean useCustomColors, String successColor, String failedColor,
                              String unstableColor) {
    super(displayName);

    this.useCustomColors = useCustomColors;

    if (useCustomColors) {
      this.successColorName = successColor;
      this.failedColorName = failedColor;
      this.unstableColorName = unstableColor;
    }
  }

  public String getSuccessColor() {
    if (!useCustomColors && (successColorName == null || successColorName.isBlank())) {
      return JenkinsPalette.GREEN.name();
    }
    return successColorName;
  }

  public void setSuccessColor(String successColor) {
    this.successColorName = successColor;
  }

  public String getFailedColor() {
    if (!useCustomColors && (failedColorName == null || failedColorName.isBlank())) {
      return JenkinsPalette.RED.name();
    }
    return failedColorName;
  }

  public void setFailedColor(String failedColor) {
    this.failedColorName = failedColor;
  }

  public String getUnstableColor() {
    if (!useCustomColors && (unstableColorName == null || unstableColorName.isBlank())) {
      return JenkinsPalette.YELLOW.name();
    }
    return unstableColorName;
  }

  public void setUnstableColor(String unstableColor) {
    this.unstableColorName = unstableColor;
  }

  public String getAbortedColor() {
    return JenkinsPalette.GREY.name();
  }

  public String getDisabledColor() {
    return JenkinsPalette.GREY.name();
  }

  public String getNotBuiltColor() {
    return Palette.BLUE.name();
  }

  public boolean isUseCustomColors() {
    return useCustomColors;
  }

  public void setUseCustomColors(boolean useCustomColors) {
    this.useCustomColors = useCustomColors;
  }

  /**
   * Creates a modern, theme-aware pie chart model for job statistics.
   * Uses ECharts API for interactive, responsive visualization.
   *
   * @return PieChartModel for ECharts rendering
   */
  public String getJobStatisticsPieChart(Map<String, Integer> stats) {
    // Create model with title
    PieChartModel model = new PieChartModel();

    if (stats.get("success") > 0) {
      model.add(new PieData("SUCCESS", stats.get("success")), JenkinsPalette.valueOf(getSuccessColor()).light());
    }
    if (stats.get("failed") > 0) {
      model.add(new PieData("FAILED", stats.get("failed")), JenkinsPalette.valueOf(getFailedColor()).light());
    }
    if (stats.get("unstable") > 0) {
      model.add(new PieData("UNSTABLE", stats.get("unstable")), JenkinsPalette.valueOf(getUnstableColor()).light());
    }
    if (stats.get("aborted") > 0) {
      model.add(new PieData("ABORTED", stats.get("aborted")), JenkinsPalette.valueOf(getAbortedColor()).normal());
    }
    if (stats.get("notBuilt") > 0) {
      model.add(new PieData("NOT BUILT", stats.get("notBuilt")), JenkinsPalette.valueOf(getNotBuiltColor()).light());
    }
    if (stats.get("disabled") > 0) {
      model.add(new PieData("DISABLED", stats.get("disabled")), JenkinsPalette.valueOf(getDisabledColor()).dark());
    }

    return new JacksonFacade().toJson(model);
  }

  /**
   * Returns job statistics as a Map
   *
   * @return Map with keys: "total", "success", "failed"
   */
  public static Map<String, Integer> getJobStatistics(Collection<TopLevelItem> jobs) {
    int total = jobs.size();
    int success = 0;
    int failed = 0;
    int unstable = 0;
    int aborted = 0;
    int disabled = 0;
    int notBuilt = 0;

    for (TopLevelItem job : jobs) {
      if (job instanceof Project<?, ?> j) {
        if (j.isDisabled()) {
          disabled++;
          continue;
        }

        Run<?, ?> lastBuild = j.getLastCompletedBuild();
        if (lastBuild != null) {
          Result result = lastBuild.getResult();
          if (result != null) {
            if (result.equals(Result.SUCCESS)) {
              success++;
            } else if (result.equals(Result.FAILURE)) {
              failed++;
            } else if (result.equals(Result.UNSTABLE)) {
              unstable++;
            } else if (result.equals(Result.ABORTED)) {
              aborted++;
            }
          }
        } else {
          notBuilt++;
        }
      }
    }

    final Map<String, Integer> stats = new HashMap<>();
    stats.put("total", total);
    stats.put("success", success);
    stats.put("failed", failed);
    stats.put("unstable", unstable);
    stats.put("aborted", aborted);
    stats.put("disabled", disabled);
    stats.put("notBuilt", notBuilt);

    return stats;
  }

  @Extension
  public static class DescriptorImpl extends Descriptor<DashboardPortlet> {
    @Override
    @NonNull
    public String getDisplayName() {
      return Messages.JobsStatusPortlet_DisplayName();
    }

    public ListBoxModel doFillSuccessColorItems() {
      return getColorItems();
    }

    public ListBoxModel doFillFailedColorItems() {
      return getColorItems();
    }

    public ListBoxModel doFillUnstableColorItems() {
      return getColorItems();
    }

    private ListBoxModel getColorItems() {
      return new ListBoxModel(Arrays.stream(JenkinsPalette.values())
          .map(it -> new ListBoxModel.Option(it.name()))
          .toList());
    }
  }
}