package in.jenkins.plugins.twister.dashboard.portlet;

import hudson.model.FreeStyleProject;
import hudson.model.Job;
import hudson.model.Result;
import hudson.model.Run;
import hudson.tasks.junit.TestResultAction;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jenkins.model.Jenkins;

public class JobsUtils {
  private JobsUtils() {
  }

  /**
   * Collects detailed information about all jobs
   *
   * @return List of JobDetail objects
   */
  public static List<JobDetail> collectJobDetails(List<Job> jobs) {
    List<JobDetail> jobDetails = new ArrayList<>();
    String rootUrl = Jenkins.get().getRootUrl();

    for (Job<?, ?> job : jobs) {
      Run<?, ?> lastBuild = job.getLastCompletedBuild();

      if (lastBuild != null) {
        Result result = lastBuild.getResult();
        String status = result != null ? result.toString() : "UNKNOWN";
        int buildNumber = lastBuild.getNumber();
        String buildUrl = rootUrl + lastBuild.getUrl();

        TestResultAction testResult = lastBuild.getAction(TestResultAction.class);
        int testTotal;
        int testSuccess;
        int testSkip;
        int testFailed;

        if (testResult == null) {
          testTotal = 0;
          testSuccess = 0;
          testSkip = 0;
          testFailed = 0;
        } else {
          testTotal = testResult.getTotalCount();
          testFailed = testResult.getFailCount();
          testSkip = testResult.getSkipCount();
          testSuccess = testTotal - (testFailed + testSkip);
        }

        jobDetails.add(
            new JobDetail(job.getName(), job.getAbsoluteUrl(), status, buildNumber, buildUrl, testTotal, testSuccess,
                testSkip, testFailed)
        );
      } else if (job instanceof FreeStyleProject && ((FreeStyleProject) job).isDisabled()) {
        jobDetails.add(
            new JobDetail(job.getName(), job.getAbsoluteUrl(), "DISABLED", 0, "", 0, 0, 0, 0)
        );
      } else {
        jobDetails.add(
            new JobDetail(job.getName(), job.getAbsoluteUrl(), "NOT-BUILT", 0, "", 0, 0, 0, 0)
        );
      }
    }

    return jobDetails;
  }

  /**
   * Escapes special characters for JSON
   *
   * @param str String to escape
   * @return Escaped string
   */
  public static String escapeJson(String str) {
    if (str == null) {
      return "";
    }
    return str.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t");
  }

  /**
   * Inner class to hold job detail information
   */
  public record JobDetail(
      String name,
      String jobUrl,
      String status,
      int buildNumber,
      String buildUrl,
      int testTotal,
      int testSuccess,
      int testSkip,
      int testFailed) {
  }
}
