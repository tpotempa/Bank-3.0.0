package pl.edu.atar.bank.worker;

import io.camunda.client.annotation.JobWorker;
import io.camunda.client.api.response.ActivatedJob;
import io.camunda.client.api.worker.JobClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

@Component
public class PrepareRefusal {

    Logger LOGGER = LoggerFactory.getLogger(PrepareRefusal.class);

    Scanner scanner = new Scanner(System.in);

    private boolean getClientDecision() {
        String clientDecision;
        while (true) {
            LOGGER.info("Do you ACCEPT (1) or REJECT (2) loan application refusal?");
            clientDecision = scanner.nextLine();
            if (Objects.equals(clientDecision, "1")) return true;
            if (Objects.equals(clientDecision, "2")) return false;
            LOGGER.info("The choice '{}' doesn't exist! Please choose valid option.", clientDecision);
        }
    }

    @JobWorker(type = "prepareRefusal", autoComplete = false)
    public void handlePrepareRefusal(final JobClient jobClient, final ActivatedJob job) {

        LOGGER.info("Started task/job name/type {}.", job.getType());
        Map<String, Object> jobVariables = job.getVariablesAsMap();
        for (Map.Entry<String, Object> entry : jobVariables.entrySet()) {
            LOGGER.info("Process variables & task/job variables (e.g. data submitted by user): {} = {}", entry.getKey(), entry.getValue());
        }

        boolean loanRefusalDecision = getClientDecision();
        jobVariables.put("loanRefusalClientAcceptance", loanRefusalDecision);

        LOGGER.info("Decision made by Client for Bank loan application refusal: CLIENT → LOAN REFUSAL ACCEPTED = {}", loanRefusalDecision ? "YES" : "NO");

        jobClient.newCompleteCommand(job).variables(jobVariables).send().join();
    }
}