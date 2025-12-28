package in.jenkins.plugins.twister.dashboard.portlet;

import edu.umd.cs.findbugs.annotations.NonNull;
import hudson.Extension;
import hudson.model.Descriptor;
import hudson.plugins.view.dashboard.DashboardPortlet;
import java.util.List;
import org.kohsuke.stapler.DataBoundConstructor;

public class TestResultOperationPortlet extends DashboardPortlet {

  @DataBoundConstructor
  public TestResultOperationPortlet(String displayName) {
    super(displayName);
  }

  /**
   * Returns job details as JSON string for client-side processing
   *
   * @return JSON string representation of job details
   */
  public String getJobDetailsAsJson() {
    List<JobsUtils.JobDetail> jobDetails = JobsUtils.collectJobDetails(getDashboard().getJobs());
    StringBuilder json = new StringBuilder("[");

    for (int i = 0; i < jobDetails.size(); i++) {
      JobsUtils.JobDetail job = jobDetails.get(i);
      if (i > 0) {
        json.append(",");
      }
      json.append("{")
          .append("\"name\":\"")
          .append(JobsUtils.escapeJson(job.name()))
          .append("\",")
          .append("\"jobUrl\":\"")
          .append(job.jobUrl())
          .append("\",")
          .append("\"status\":\"")
          .append(job.status())
          .append("\",")
          .append("\"buildNumber\":")
          .append(job.buildNumber())
          .append(",")
          .append("\"buildUrl\":\"")
          .append(JobsUtils.escapeJson(job.buildUrl()))
          .append("\",")
          .append("\"testTotal\":")
          .append(job.testTotal())
          .append(",")
          .append("\"testSuccess\":")
          .append(job.testSuccess())
          .append(",")
          .append("\"testSkip\":")
          .append(job.testSkip())
          .append(",")
          .append("\"testFailed\":")
          .append(job.testFailed())
          .append("}");
    }

    json.append("]");
    return json.toString();
  }

  @Extension
  public static class DescriptorImpl extends Descriptor<DashboardPortlet> {
    @Override
    @NonNull
    public String getDisplayName() {
      return Messages.TestResultOperationPortlet_DisplayName();
    }
  }
}
