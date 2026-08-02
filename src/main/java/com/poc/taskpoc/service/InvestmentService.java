package com.poc.taskpoc.service;

import com.poc.taskpoc.config.JbpmConfig;
import com.poc.taskpoc.dto.InvestmentRequest;
import com.poc.taskpoc.dto.InvestmentResponse;
import com.poc.taskpoc.entity.Company;
import com.poc.taskpoc.repository.CompanyRepository;
import org.jbpm.services.api.ProcessService;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InvestmentService {

        private final ProcessService processService;
        private final CompanyRepository companyRepository;

        public InvestmentService(ProcessService processService, CompanyRepository companyRepository) {
                this.processService = processService;
                this.companyRepository = companyRepository;
        }

        public InvestmentResponse initiateInvestment(InvestmentRequest request) {
                Company newCompany = new Company();
                newCompany.setInvestorName(request.getInvestorName());
                newCompany.setInvestorEmail(request.getInvestorEmail());
                newCompany.setCompanyName(request.getCompanyName());
                newCompany.setInvestmentAmount(request.getInvestmentAmount());
                newCompany.setNationalId(request.getNationalId());
                newCompany.setTaxId(request.getTaxId());
                Company savedCompany = companyRepository.save(newCompany);

                Map<String, Object> params = new HashMap<>();
                params.put("investorName", savedCompany.getInvestorName());
                params.put("id", savedCompany.getId());
                params.put("investorEmail", savedCompany.getInvestorEmail());
                params.put("companyName", savedCompany.getCompanyName());
                params.put("investmentAmount", savedCompany.getInvestmentAmount());
                params.put("nationalId", savedCompany.getNationalId());
                params.put("taxId", savedCompany.getTaxId());
                params.put("idRetryCount", 0);
                params.put("taxRetryCount", 0);
                params.put("regRetryCount", 0);
                params.put("approvalsCount", 0);
                params.put("rejectionsCount", 0);

                String sla = request.getSlaDuration() != null ? request.getSlaDuration() : "PT24H";
                params.put("slaDuration", sla);
                params.put("groupsList", List.of("HR", "Back office", "Sales", "Manager", "Admin"));

                Long processInstanceId = processService.startProcess(
                                JbpmConfig.DEPLOYMENT_ID,
                                JbpmConfig.PROCESS_ID,
                                params);

                params.put("processInstanceId", processInstanceId);

                return mapToResponse(params);
        }

        private InvestmentResponse mapToResponse(Map<String, Object> workflow) {
                InvestmentResponse response = new InvestmentResponse();
                response.setProcessInstanceId((Long) workflow.get("processInstanceId"));
                response.setInvestorName((String) workflow.get("investorName"));
                response.setInvestorEmail((String) workflow.get("investorEmail"));
                response.setCompanyName((String) workflow.get("companyName"));
                response.setNationalId((String) workflow.get("nationalId"));
                response.setTaxId((String) workflow.get("taxId"));

                Object amount = workflow.get("investmentAmount");
                if (amount instanceof Number) {
                        response.setInvestmentAmount(((Number) amount).doubleValue());
                }

                response.setStatus("STARTED");

                return response;
        }
}