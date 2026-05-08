package pl.edu.atar.bank.worker;

import io.camunda.client.annotation.JobWorker;
import io.camunda.client.api.response.ActivatedJob;
import io.camunda.client.api.worker.JobClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CheckDebts {

    Logger LOGGER = LoggerFactory.getLogger(CheckDebts.class);

    @JobWorker(type = "checkDebts", autoComplete = false)
    public void handleCheckDebts(final JobClient jobClient, final ActivatedJob job) {

        LOGGER.info("Started task/job name/type {}.", job.getType());
        Map<String, Object> jobVariables = job.getVariablesAsMap();
        for (Map.Entry<String, Object> entry : jobVariables.entrySet()) {
            LOGGER.info("Process variables & task/job variables (e.g. data submitted by user): {} = {}", entry.getKey(), entry.getValue());
        }

        LOGGER.info("Checking debts!");

        jobClient.newCompleteCommand(job).variables(jobVariables).send().join();
    }
}