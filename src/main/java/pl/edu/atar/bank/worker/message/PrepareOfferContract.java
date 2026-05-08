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

import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

@Component
public class PrepareOfferContract {

    Logger LOGGER = LoggerFactory.getLogger(PrepareOfferContract.class);

    @Autowired
    private CamundaClient client;

    Scanner scanner = new Scanner(System.in);
    private String getClientDecision() {
        String clientDecision;
        while (true) {
            LOGGER.info("Do you ACCEPT (1) or REJECT (2) or would like to NEGOTIATE (3) offer?");
            clientDecision = scanner.nextLine();
            if (Objects.equals(clientDecision, "1")) return "approval";
            if (Objects.equals(clientDecision, "2")) return "rejection";
            if (Objects.equals(clientDecision, "3")) return "negotiation";
            LOGGER.info("The choice '{}' doesn't exist! Please choose valid option.", clientDecision);
        }
    }

    @JobWorker(type = "prepareOfferContract", autoComplete = false)
    public void handlePrepareOfferContract(final JobClient jobClient, final ActivatedJob job) {

        LOGGER.info("Started task/job name/type {}.", job.getType());
        Map<String, Object> jobVariables = job.getVariablesAsMap();
        for (Map.Entry<String, Object> entry : jobVariables.entrySet()) {
            LOGGER.info("Process variables & task/job variables (e.g. data submitted by user): {} = {}", entry.getKey(), entry.getValue());
        }

        String applicationId = jobVariables.get("applicationId").toString();
        String applicantNationalId = jobVariables.get("applicantNationalId").toString();

        jobVariables.put("applicationId", applicationId);
        jobVariables.put("applicantNationalId", applicantNationalId);
        jobVariables.put("offerContract", "Offer (36 months, 8%). Contract should be signed withing 7 days.");

        String messageName = ProcessConstants.BPMN_PROCESS_MESSAGE_BANK_OFFER_CONTRACT_INVOCATION;
        client.newPublishMessageCommand().messageName(messageName).correlationKey(applicationId).variables(jobVariables).send().join();

        LOGGER.info("Message name (sent): {}", messageName);
        LOGGER.info("Correlation key (sent): {}", applicationId);
        LOGGER.info("Then process instance goes into subscription mode with use of catching message event.");

        String offerDecision = getClientDecision();
        jobVariables.put("offerClientDecision", offerDecision);

       LOGGER.info("Decision made by Client for Bank offer: CLIENT → OFFER {}", offerDecision.toUpperCase());

        jobClient.newCompleteCommand(job).variables(jobVariables).send().join();
    }
}