package com.tools.documentum.onboarding;

import com.tools.documentum.onboarding.documentum.DocumentumClient;
import com.tools.documentum.onboarding.dto.*;
import com.tools.documentum.onboarding.service.ValidationService;
import com.tools.documentum.onboarding.validator.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ValidationStressTest {

    @Mock
    private DocumentumClient documentumClient;

    private ValidationService validationService;

    @BeforeEach
    public void setUp() {
        // Construct the list of validators
        List<OnboardingValidator> validators = List.of(
            new ApplicationValidator(),
            new CabinetValidator(documentumClient),
            new GroupValidator(documentumClient),
            new AclValidator(documentumClient),
            new FolderValidator(documentumClient),
            new PicklistValidator(documentumClient),
            new TypeValidator(documentumClient),
            new AclRuleValidator()
        );
        validationService = new ValidationService(validators, documentumClient);
    }

    private ApplicationDefinition createLargePayload() {
        ApplicationDefinition definition = new ApplicationDefinition();
        definition.version = "1.0";

        // Application metadata
        ApplicationInfo app = new ApplicationInfo();
        app.name = "LARGEAPP";
        app.owner = "Stress Test Team";
        definition.application = app;

        // Cabinet
        CabinetInfo cab = new CabinetInfo();
        cab.name = "LARGEAPP";
        definition.cabinet = cab;

        // 50 Groups
        definition.groups = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            GroupDefinition g = new GroupDefinition();
            g.name = "group_" + i;
            definition.groups.add(g);
        }

        // 50 ACLs
        definition.acls = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            ACLDefinition a = new ACLDefinition();
            a.name = "acl_" + i;
            definition.acls.add(a);
        }

        // 50 Folders
        definition.folders = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            FolderDefinition f = new FolderDefinition();
            f.path = "/LARGEAPP/folder_" + i;
            definition.folders.add(f);
        }

        // 10 Picklists
        definition.picklists = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            PicklistDefinition pl = new PicklistDefinition();
            pl.name = "picklist_" + i;
            pl.data = new ArrayList<>();
            PicklistValue val = new PicklistValue();
            val.value = "val";
            val.display = "display";
            pl.data.add(val);
            definition.picklists.add(pl);
        }

        // 20 Custom Types with multiple attributes
        definition.types = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            TypeDefinition t = new TypeDefinition();
            t.name = "type_" + (char)('a' + (i - 1));
            t.supertype = "dm_document";
            t.defaultAcl = "acl_1";
            t.attributes = new ArrayList<>();
            for (int j = 1; j <= 5; j++) {
                AttributeDefinition attr = new AttributeDefinition();
                attr.name = "attr_" + (char)('a' + (j - 1));
                attr.mandatory = false;
                t.attributes.add(attr);
            }
            definition.types.add(t);
        }

        // 50 ACL Rules
        definition.aclRules = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            ACLRuleDefinition r = new ACLRuleDefinition();
            r.ruleName = "rule_" + i;
            r.group = "group_1";
            r.acl = "acl_1";
            r.targetType = "type_a";
            r.folderPattern = "/LARGEAPP/folder_1/*";
            definition.aclRules.add(r);
        }

        return definition;
    }

    @Test
    public void testConcurrentValidationStress() throws InterruptedException, ExecutionException {
        // Setup mocks
        when(documentumClient.exists(anyString(), anyString())).thenReturn(false);
        when(documentumClient.exists("TYPE", "dm_document")).thenReturn(true);

        // Prepare large payload
        ApplicationDefinition largePayload = createLargePayload();

        // 20 concurrent threads running 100 validation tasks
        int numThreads = 20;
        int numTasks = 100;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        List<Callable<ValidateResponse>> tasks = new ArrayList<>();
        for (int i = 0; i < numTasks; i++) {
            tasks.add(() -> validationService.validate(largePayload));
        }

        System.out.println("Starting stress test with " + numTasks + " concurrent validations across " + numThreads + " threads...");
        long startTime = System.nanoTime();

        List<Future<ValidateResponse>> futures = executor.invokeAll(tasks);

        long endTime = System.nanoTime();
        double durationMs = (endTime - startTime) / 1_000_000.0;
        System.out.println("Stress test completed in " + durationMs + " ms. Average validation duration: " + (durationMs / numTasks) + " ms");

        for (Future<ValidateResponse> future : futures) {
            ValidateResponse response = future.get();
            if (!response.valid) {
                System.out.println("Stress validation failed with errors: " + response.errors);
            }
            assertTrue(response.valid);
            assertNotNull(response.plan);
            assertTrue(response.errors.isEmpty());
            
            // Verify plan elements are correctly filtered/copied
            assertEquals(50, response.plan.groups.size());
            assertEquals(50, response.plan.acls.size());
            assertEquals(50, response.plan.folders.size());
            assertEquals(10, response.plan.picklists.size());
            assertEquals(20, response.plan.types.size());
            assertEquals(50, response.plan.aclRules.size());
        }

        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }
}
