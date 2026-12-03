package io.mosip.testrig.apirig.partner.testscripts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;
import org.testng.ITest;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.mosip.testrig.apirig.dbaccess.DBManager;
import io.mosip.testrig.apirig.dto.OutputValidationDto;
import io.mosip.testrig.apirig.dto.TestCaseDTO;
import io.mosip.testrig.apirig.partner.utils.PMSConfigManager;
import io.mosip.testrig.apirig.partner.utils.PMSUtil;
import io.mosip.testrig.apirig.testrunner.BaseTestCase;
import io.mosip.testrig.apirig.testrunner.HealthChecker;
import io.mosip.testrig.apirig.utils.AdminTestException;
import io.mosip.testrig.apirig.utils.AuthenticationTestException;
import io.mosip.testrig.apirig.utils.GlobalConstants;
import io.mosip.testrig.apirig.utils.OutputValidationUtil;
import io.mosip.testrig.apirig.utils.SecurityXSSException;

public class AuditValidator extends PMSUtil implements ITest {
	private static final Logger logger = Logger.getLogger(AuditValidator.class);
	protected String testCaseName = "";

	/**
	 * get current testcaseName
	 */
	@Override
	public String getTestName() {
		return testCaseName;
	}

	@BeforeClass
	public static void setLogLevel() {
		if (PMSConfigManager.IsDebugEnabled())
			logger.setLevel(Level.ALL);
		else
			logger.setLevel(Level.ERROR);
	}

	/**
	 * Data provider class provides test case list
	 * 
	 * @return object of data provider
	 */
	@DataProvider(name = "testcaselist")
	public Object[] getTestCaseList(ITestContext context) {
		String ymlFile = context.getCurrentXmlTest().getLocalParameters().get("ymlFile");
		logger.info("Started executing yml: " + ymlFile);
		return getYmlTestData(ymlFile);
	}

	@Test(dataProvider = "testcaselist")
	public void test(TestCaseDTO testCaseDTO) throws AuthenticationTestException, AdminTestException, SecurityXSSException {
		testCaseName = testCaseDTO.getTestCaseName();
		testCaseName = PMSUtil.isTestCaseValidForExecution(testCaseDTO);
		if (HealthChecker.signalTerminateExecution) {
			throw new SkipException(
					GlobalConstants.TARGET_ENV_HEALTH_CHECK_FAILED + HealthChecker.healthCheckFailureMapS);
		}
		String[] templateFields = testCaseDTO.getTemplateFields();
		List<String> queryProp = Arrays.asList(templateFields);
		logger.info(queryProp);

		String query = testCaseDTO.getEndPoint();
		if (query == null || query.isBlank()) {
			throw new AdminTestException("AuditValidator requires an endPoint query in the test case yml");
		}

		query = query.replace("$RUNCONTEXT$", BaseTestCase.runContext);
		logger.info(query);
		Map<String, Object> response = DBManager.executeQueryAndGetRecord(testCaseDTO.getRole(), query);

		Map<String, List<OutputValidationDto>> objMap = new HashMap<>();
		List<OutputValidationDto> objList = new ArrayList<>();
		OutputValidationDto objOpDto = new OutputValidationDto();
		if (response.size() > 0) {

			objOpDto.setStatus("PASS");
		} else {
			objOpDto.setStatus(GlobalConstants.FAIL_STRING);
		}

		objList.add(objOpDto);
		objMap.put(GlobalConstants.EXPECTED_VS_ACTUAL, objList);

		if (!OutputValidationUtil.publishOutputResult(objMap))
			throw new AdminTestException("Failed at output validation");
	}

	/**
	 * The method ser current test name to result
	 * 
	 * @param result
	 */
	@AfterMethod(alwaysRun = true)
	public void setResultTestName(ITestResult result) {

		// Rows are stored with the Keycloak user name: <runContext>pms-<id> (auth partner) or
		// <currentModule>-<id> (partner). Delete only this run's rows.
		String deleteQuery = "delete from audit.app_audit_log where cr_by IN ('"
				+ BaseTestCase.currentModule + "-" + PMSConfigManager.getproperty("partner_userName") + "','"
				+ BaseTestCase.runContext + PMSConfigManager.getproperty("partner_auth_userName") + "')";
		logger.info(deleteQuery);
		DBManager.executeQueryAndDeleteRecord("audit", deleteQuery);

		result.setAttribute("TestCaseName", testCaseName);
	}
}
