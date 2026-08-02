package com.poc.taskpoc.config;

import com.poc.taskpoc.handler.NotifyEscalationHandler;
import com.poc.taskpoc.handler.NotifyInvestorHandler;
import com.poc.taskpoc.handler.RegisterCompanyHandler;
import com.poc.taskpoc.handler.VerifyNationalIdHandler;
import com.poc.taskpoc.handler.VerifyTaxClearanceHandler;
import com.poc.taskpoc.listener.JbpmListener;
import org.jbpm.kie.services.impl.KModuleDeploymentUnit;
import org.jbpm.services.api.DeploymentService;
import org.jbpm.services.api.model.DeployedUnit;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.ReleaseId;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.manager.RuntimeEngine;
import org.kie.api.runtime.manager.RuntimeManager;
import org.kie.internal.runtime.manager.context.EmptyContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ResourceLoader;

@Configuration
@Order(1)
public class DeploymentConfig implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DeploymentConfig.class);

    private final DeploymentService deploymentService;
    private final ResourceLoader resourceLoader;
    private final VerifyTaxClearanceHandler verifyTaxClearanceHandler;
    private final VerifyNationalIdHandler verifyNationalIdHandler;
    private final RegisterCompanyHandler registerCompanyHandler;
    private final NotifyInvestorHandler notifyInvestorHandler;
    private final NotifyEscalationHandler notifyEscalationHandler;

    public DeploymentConfig(
            DeploymentService deploymentService,
            ResourceLoader resourceLoader,
            VerifyTaxClearanceHandler verifyTaxClearanceHandler,
            VerifyNationalIdHandler verifyNationalIdHandler,
            RegisterCompanyHandler registerCompanyHandler,
            NotifyInvestorHandler notifyInvestorHandler,
            NotifyEscalationHandler notifyEscalationHandler) {

        this.deploymentService = deploymentService;
        this.resourceLoader = resourceLoader;
        this.verifyTaxClearanceHandler = verifyTaxClearanceHandler;
        this.verifyNationalIdHandler = verifyNationalIdHandler;
        this.registerCompanyHandler = registerCompanyHandler;
        this.notifyInvestorHandler = notifyInvestorHandler;
        this.notifyEscalationHandler = notifyEscalationHandler;
    }

    @Override
    public void run(ApplicationArguments args) {

        try {

            KieServices ks = KieServices.Factory.get();

            ReleaseId releaseId = ks.newReleaseId(
                    JbpmConfig.GROUP_ID,
                    JbpmConfig.ARTIFACT_ID,
                    JbpmConfig.VERSION);

            KieFileSystem kfs = ks.newKieFileSystem();

            kfs.generateAndWritePomXML(releaseId);

            kfs.write(
                    "src/main/resources/bpmn/workFlow.bpmn2",
                    ks.getResources().newInputStreamResource(
                            resourceLoader
                                    .getResource("classpath:bpmn/workFlow.bpmn2")
                                    .getInputStream()));

            kfs.write(
                    "src/main/resources/rules/riskRules.drl",
                    ks.getResources().newInputStreamResource(
                            resourceLoader
                                    .getResource("classpath:rules/riskRules.drl")
                                    .getInputStream()));

            kfs.writeKModuleXML(
                    ks.newKieModuleModel().toXML());

            KieBuilder kieBuilder = ks.newKieBuilder(kfs);

            kieBuilder.buildAll();

            log.info("KieBuilder: {}",
                    kieBuilder.getResults().getMessages());

            if (kieBuilder.getResults().hasMessages(Message.Level.ERROR)) {

                log.error(" Errors:\n{}",
                        kieBuilder.getResults());

                return;
            }

            KModuleDeploymentUnit deploymentUnit = new KModuleDeploymentUnit(
                    JbpmConfig.GROUP_ID,
                    JbpmConfig.ARTIFACT_ID,
                    JbpmConfig.VERSION);

            String deploymentId = deploymentUnit.getIdentifier();

            if (!deploymentService.isDeployed(deploymentId)) {
                deploymentService.deploy(deploymentUnit);
            }

            log.info(" ID : {}", deploymentId);

            DeployedUnit deployedUnit = deploymentService.getDeployedUnit(deploymentId);

            RuntimeManager runtimeManager = deployedUnit.getRuntimeManager();

            RuntimeEngine runtimeEngine = runtimeManager.getRuntimeEngine(EmptyContext.get());

            KieSession kieSession = runtimeEngine.getKieSession();

            // Register listeners
            kieSession.addEventListener(new JbpmListener());

            // Register Work Item Handlers
            kieSession.getWorkItemManager().registerWorkItemHandler(
                    "CheckTaxClearance",
                    verifyTaxClearanceHandler);

            kieSession.getWorkItemManager().registerWorkItemHandler(
                    "VerifyNationalId",
                    verifyNationalIdHandler);

            kieSession.getWorkItemManager().registerWorkItemHandler(
                    "Service Task",
                    new org.kie.api.runtime.process.WorkItemHandler() {
                        @Override
                        public void executeWorkItem(org.kie.api.runtime.process.WorkItem workItem,
                                org.kie.api.runtime.process.WorkItemManager manager) {
                            String interfaceName = (String) workItem.getParameter("Interface");
                            if ("verifyNationalId".equals(interfaceName)) {
                                verifyNationalIdHandler.executeWorkItem(workItem, manager);
                            } else if ("checkTaxClearance".equals(interfaceName)) {
                                verifyTaxClearanceHandler.executeWorkItem(workItem, manager);
                            } else if ("RegisterCompany".equals(interfaceName)) {
                                registerCompanyHandler.executeWorkItem(workItem, manager);
                            } else if ("NotifyInvestor".equals(interfaceName)) {
                                notifyInvestorHandler.executeWorkItem(workItem, manager);
                            } else if ("NotifyIEscalation".equals(interfaceName)) {
                                notifyEscalationHandler.executeWorkItem(workItem, manager);
                            } else {
                                log.warn("Task: {}", interfaceName);
                                manager.abortWorkItem(workItem.getId());
                            }
                        }

                        @Override
                        public void abortWorkItem(org.kie.api.runtime.process.WorkItem workItem,
                                org.kie.api.runtime.process.WorkItemManager manager) {
                            String interfaceName = (String) workItem.getParameter("Interface");
                            if ("verifyNationalId".equals(interfaceName)) {
                                verifyNationalIdHandler.abortWorkItem(workItem, manager);
                            } else if ("checkTaxClearance".equals(interfaceName)) {
                                verifyTaxClearanceHandler.abortWorkItem(workItem, manager);
                            } else if ("RegisterCompany".equals(interfaceName)) {
                                registerCompanyHandler.abortWorkItem(workItem, manager);
                            } else if ("NotifyInvestor".equals(interfaceName)) {
                                notifyInvestorHandler.abortWorkItem(workItem, manager);
                            } else if ("NotifyIEscalation".equals(interfaceName)) {
                                notifyEscalationHandler.abortWorkItem(workItem, manager);
                            } else {
                                manager.abortWorkItem(workItem.getId());
                            }
                        }
                    });

            log.info("Registered1  : CheckTaxClearance");
            log.info("Registered2  : VerifyNationalId");
            log.info("Registered3  : Service Task (Router)");

        } catch (Exception e) {

            log.error(" failed", e);

        }

    }

}