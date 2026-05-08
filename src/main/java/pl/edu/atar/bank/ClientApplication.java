package pl.edu.atar.bank;

import io.camunda.client.CamundaClient;
import io.camunda.client.annotation.Deployment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Deployment(resources = "classpath*:/model/*.*")
public class ClientApplication implements CommandLineRunner {

	private static final Logger LOG = LoggerFactory.getLogger(ClientApplication.class);

	@Autowired
	private CamundaClient client;

	@Override
	public void run(final String... args) {
		var bpmnProcessId = "ClientLoanApplication";

		var result = client.newCreateInstanceCommand()
				.bpmnProcessId(bpmnProcessId)
				.latestVersion()
				.send()
				.join();

		LOG.info("Started a process instance: {}", result.getProcessInstanceKey());
	}

	public static void main(String[] args) {
		SpringApplication.run(ClientApplication.class, args);
	}
}