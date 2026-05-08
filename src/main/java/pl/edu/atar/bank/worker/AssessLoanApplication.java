package pl.edu.atar.bank.worker;

import io.camunda.client.annotation.JobWorker;
import io.camunda.client.api.response.ActivatedJob;
import io.camunda.client.api.worker.JobClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.edu.atar.bank.util.RandomSelector;

import java.util.List;
import java.util.Map;

@Component
public class AssessLoanApplication {

    Logger LOGGER = LoggerFactory.getLogger(AssessLoanApplication.class);

    private final RandomSelector<Boolean> decisionSelector = new RandomSelector<>(List.of(true, false));;

    @JobWorker(type = "assessLoanApplication", autoComplete = false)
    public void handleAssessLoanApplication(final JobClient jobClient, final ActivatedJob job) {

        LOGGER.info("Started task/job name/type {}.", job.getType());
        Map<String, Object> jobVariables = job.getVariablesAsMap();
        for (Map.Entry<String, Object> entry : jobVariables.entrySet()) {
            LOGGER.info("Process variables & task/job variables (e.g. data submitted by user): {} = {}", entry.getKey(), entry.getValue());
        }

        boolean loanApplicationDecision = decisionSelector.getRandom();
        jobVariables.put("loanApplicationBankAcceptance", loanApplicationDecision);

        LOGGER.info("Random decision made by Bank for Client loan application: BANK → LOAN APPLICATION ACCEPTED = {}", loanApplicationDecision ? "YES" : "NO");

        jobClient.newCompleteCommand(job).variables(jobVariables).send().join();
    }
}