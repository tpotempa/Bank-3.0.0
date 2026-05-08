package pl.edu.atar.bank.worker.message;

import io.camunda.client.CamundaClient;
import io.camunda.client.annotation.JobWorker;
import io.camunda.client.api.response.ActivatedJob;
import io.camunda.client.api.worker.JobClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import pl.edu.atar.bank.ProcessConstants;
import pl.edu.atar.bank.util.RandomSelector;

import java.util.Map;

@Component
public class FillSendLoanApplication {

    Logger LOGGER = LoggerFactory.getLogger(FillSendLoanApplication.class);

    @Autowired
    private CamundaClient client;

    @JobWorker(type = "fillSendLoanApplication", autoComplete = false)
    public void handleFillSendLoanApplication(final JobClient jobClient, final ActivatedJob job) {

        LOGGER.info("Started task/job name/type {}.", job.getType());
        Map<String, Object> jobVariables = job.getVariablesAsMap();
        for (Map.Entry<String, Object> entry : jobVariables.entrySet()) {
            LOGGER.info("Process variables & task/job variables (e.g. data submitted by user): {} = {}", entry.getKey(), entry.getValue());
        }

        RandomSelector<String> rs = new RandomSelector<>();
        String applicationId = rs.generateRandom(40);
        String applicantNationalId = rs.generateRandom(11, "0123456789");

        jobVariables.put("applicationId", applicationId);
        jobVariables.put("applicantNationalId", applicantNationalId);

        String messageName = ProcessConstants.BPMN_PROCESS_MESSAGE_CLIENT_LOAN_APPLICATION_INVOCATION;
        client.newPublishMessageCommand().messageName(messageName).correlationKey(applicationId).variables(jobVariables).send().join();

        LOGGER.info("Message name (sent): {}", messageName);
        LOGGER.info("Correlation key (created and sent): {}", applicationId);
        LOGGER.info("Then process instance goes into subscription mode with use of catching message event.");

        LOGGER.info("The application filled and sent!");

        jobClient.newCompleteCommand(job).variables(jobVariables).send().join();
    }
}