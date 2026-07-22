# Execution Flow for Onboarding Validation

This document traces the exact sequence of Java classes and methods called when you send the sample onboarding JSON to the `/api/v1/validate` API. 

---

## High-Level Visual Flow
```mermaid
sequenceDiagram
    participant Client as REST Client (e.g. Postman)
    participant Controller as ValidateController
    participant Service as ValidationService
    participant Validators as Onboarding Validators
    participant ClientDoc as DfcDocumentumClient
    participant Docbase as Documentum Repository

    Client->>Controller: POST /api/v1/validate (JSON)
    Controller->>Controller: Parse JSON into Java Object
    Controller->>Service: validate(definition)
    
    rect rgb(240, 248, 255)
        note right of Service: Runs all 8 validators sequentially
        Service->>Validators: validate(definition)
        Validators->>ClientDoc: exists(type, name)
        ClientDoc->>Docbase: Execute DQL Query
        Docbase-->>ClientDoc: Query results (Exists: True/False)
        ClientDoc-->>Validators: boolean exists
    end

    Validators-->>Service: Return validation errors
    Service-->>ClientDoc: Query exists for each defined resource (groups, ACLs, cabinets, folders, picklists, types)
    ClientDoc-->>Service: Return resource existence status
    Service-->>Controller: Return consolidated response (valid, plan, errors)
    Controller-->>Client: HTTP 200 (JSON Response)
```

---

## Step-by-Step Execution Journey

### Step 1: The Gateway (API Controller)
**Class**: ValidateController.java  
**Method**: `validate(String jsonInput)`

1. **Receiving Payload**: The REST client sends a POST request with the JSON payload to `/api/v1/validate`.
2. **Parsing**: The controller uses Jackson's `ObjectMapper` to convert the raw JSON text into a Java object structure (`ApplicationDefinition` DTO).
   - *Layman Explanation*: It translates the text layout into a structured Java checklist that the program can read.
3. **Execution Hand-off**: If the JSON is syntactically correct, it invokes the `ValidationService`.

---

### Step 2: The Coordinator (Service Layer)
**Class**: ValidationService.java  
**Method**: `validate(ApplicationDefinition applicationDefinition)`

1. **Initialization**: Starts an execution timer and prepares a list (`allErrors`) to hold any problems found.
2. **Looping Validators**: Sequentially executes every Java validator class that implements the `OnboardingValidator` interface.
   - *Layman Explanation*: It acts like a manager who goes through a checklist of 8 inspectors, asking each inspector in turn to review their specific section of the blueprint.
3. **Structured Plan Compilation**: If no validation errors are found, it queries the Docbase (via `DfcDocumentumClient`) to determine which resources defined in the input are **missing** (do not yet exist).
   - Only missing groups, ACLs, cabinets, folders, picklists, and custom types are added to the plan definition.
   - ACL Rules and onboarding version/application metadata are preserved as-is.
   - This results in a structured `ApplicationDefinition` plan that can be sent directly to the `/api/v1/apply` endpoint.

---

### Step 3: Inspector Inspections (Validators)

Each validator processes its section of the input data:

#### Inspector A: Schema Validation
**Class**: ApplicationValidator.java
* **What it checks**: Checks that the input payload contains a valid schema `version` ("1.0"), application name ("TRACS"), and application owner ("Records Team").
* **Result for this JSON**: **Passed**.

#### Inspector B: Cabinet Details
**Class**: CabinetValidator.java
* **What it checks**: Checks if the cabinet name `POC` consists of uppercase alphabets only and does not exceed the maximum allowed length of 255 characters. It then queries the Documentum Docbase using DfcDocumentumClient to make sure a cabinet named `/POC` does not already exist.
* **Result for this JSON**: If `/POC` already exists in the Documentum repository, it fails and logs:
  `"Cabinet 'POC' already exists in the Docbase."`

#### Inspector C: Folder Details
**Class**: FolderValidator.java
* **What it checks**: Validates folder paths: `/TRACS/Incoming`, `/TRACS/Active`, `/TRACS/Archive`.
  1. *Rule*: Folder paths must start with a `/`.
  2. *Rule*: Folders must reside within the defined cabinet (`/POC`).
  3. *Rule*: Path folder components must have alphanumeric characters, underscores, hyphens, and ampersands (`_`, `-`, `&`) only.
  4. *Rule*: Each folder component must not exceed 255 characters.
  5. *Rule*: Checks that no duplicate folder paths are defined in the input list.
* **Result for this JSON**: **Failed**. Since all three paths start with `/TRACS` instead of `/POC`, the validator flags these errors and stops checking further:
  - `"Folder path '/TRACS/Incoming' must be inside the defined cabinet '/POC'."`
  - `"Folder path '/TRACS/Active' must be inside the defined cabinet '/POC'."`
  - `"Folder path '/TRACS/Archive' must be inside the defined cabinet '/POC'."`

#### Inspector D: Group Details
**Class**: GroupValidator.java
* **What it checks**: Validates groups `TRACS_ADMIN` and `TRACS_USER`.
  1. *Rule*: No duplicate group names in the payload. (Passed)
  2. *Rule*: Group names must contain only alphanumeric characters and underscores. (Passed)
  3. *Rule*: Group names must not exceed the maximum allowed length of 32 characters. (Passed)
  4. *Rule*: Queries the Docbase to verify that they do not already exist. (Passed, assuming they are new).
* **Result for this JSON**: **Passed**.

#### Inspector E: Access Control Lists (ACLs)
**Class**: AclValidator.java
* **What it checks**: Validates ACLs `TRACS_ADMIN_ACL` and `TRACS_USER_ACL`.
  1. *Rule*: No duplicates. (Passed)
  2. *Rule*: ACL names must be alphanumeric/underscores. (Passed)
  3. *Rule*: ACL names must not exceed the maximum allowed length of 32 characters. (Passed)
  4. *Rule*: Queries Docbase to make sure they do not already exist.
* **Result for this JSON**: **Passed**.

#### Inspector F: Documentum Picklists
**Class**: PicklistValidator.java
* **What it checks**: Validates picklists `tracs_document_category` and `tracs_document_status`.
  1. *Rule*: Picklist name is not null/empty. (Passed)
  2. *Rule*: No duplicates in input. (Passed)
  3. *Rule*: Picklist names must not exceed the maximum allowed length of 32 characters. (Passed)
  4. *Rule*: Queries the Documentum system table (`dm_registered`) to ensure no database table with this name already exists.
* **Result for this JSON**: **Passed**.

#### Inspector G: Custom Types & Attributes
**Class**: TypeValidator.java
* **What it checks**: Validates the type definition `tracs_document`.
  1. *Rule*: Custom type name must be lowercase and underscores only. (`tracs_document` passes).
  2. *Rule*: Custom type name must not exceed the maximum allowed length of 32 characters. (Passed)
  3. *Rule*: The supertype `dm_document` must exist in the Documentum system. (`dm_document` is a core type, so this passes).
  4. *Rule*: The custom type itself must not already exist in the Docbase. (Passed).
  5. *Rule*: Attributes (`document_category`, `document_status`, `business_unit`) must be lowercase and underscores only. (Passed).
  6. *Rule*: Attribute names must not exceed the maximum allowed length of 32 characters. (Passed)
  7. *Rule*: Attributes must have a `mandatory` flag specified as `true` or `false` explicitly.
  8. *Rule*: Attribute names must be unique within the custom type.
* **Result for this JSON**: **Passed**.

#### Inspector H: ACL Assignment Rules (ACL Rules)
**Class**: AclRuleValidator.java
* **What it checks**: Checks assigning rules `ADMIN_RULE` and `USER_RULE`.
  1. *Rule*: No duplicate rule names in input. (Passed)
  2. *Rule*: Rule names must be alphanumeric and underscores only. (Passed)
  3. *Rule*: Rule names must not exceed the maximum allowed length of 32 characters. (Passed)
  4. *Rule*: Group referenced (e.g. `TRACS_ADMIN`) must exist in the input payload. (Passed)
  5. *Rule*: ACL referenced (e.g. `TRACS_ADMIN_ACL`) must exist in the input payload. (Passed)
  6. *Rule*: Target Type referenced (e.g. `tracs_document`) must exist in the input payload or be the core `dm_document` type. (Passed)
  7. *Rule*: The wildcard folder path pattern must start with `/` and resolve to a base path defined under either the cabinet or the folders list.
     - `USER_RULE` uses folderPattern `/TRACS/Active/*`. The base path is `/TRACS/Active` which is in the input folders list. (Passed)
     - `ADMIN_RULE` uses folderPattern `/TRACS/*`. The base path is `/TRACS`. The cabinet defined is `/POC` and folders are `/TRACS/Incoming`, etc. The path `/TRACS` itself is not declared anywhere as a cabinet or folder. (Failed)
* **Result for this JSON**: **Failed**. The validator registers the following error:
  `"Rule 'ADMIN_RULE' folder pattern '/TRACS/*' base path '/TRACS' is not defined in the input cabinet or folders."`

---

### Step 4: The Compilation & Response
**Class**: ValidationService.java / ValidateController.java

1. **Consolidation**: The `ValidationService` collects all error strings from the validators.
2. **Outcome Evaluation**:
   - Since errors were found, it sets `valid = false` and clears the onboarding plan (`plan = null`).
   - Logs the completed runtime duration and error counts to the console.
3. **Response Rendering**: The controller serializes the `ValidateResponse` object back to JSON and returns it to the client with an HTTP `200 OK` status.

---

# Execution Flow for Onboarding Apply

This section traces the sequence of classes and transactions executed when a client sends an onboarding plan to the `/api/v1/apply` API.

## High-Level Visual Apply Flow
```mermaid
sequenceDiagram
    participant Client as REST Client
    participant Controller as ApplyController / ApplyService
    participant ClientDoc as DfcDocumentumClient
    participant Handlers as Apply Handlers (Order 1-6)
    participant Docbase as Documentum Repository

    Client->>Controller: POST /api/v1/apply (JSON Plan)
    Controller->>Controller: Run ValidationService.validate()
    alt Validation Fails
        Controller-->>Client: Return status: FAILED (with errors)
    else Validation Passes
        Controller->>ClientDoc: beginTransaction()
        Note over Controller, ClientDoc: SessionManager Transaction Starts
        
        rect rgb(240, 255, 240)
            note right of Controller: Phase 1: Core Metadata (Order < 5)
            Controller->>Handlers: apply(definition) (Order 1 to 4)
            Handlers->>ClientDoc: exists(type, name)
            ClientDoc-->>Handlers: Exists check status
            alt Object does NOT exist
                Handlers->>ClientDoc: createCabinet() / createFolder() / createGroup() / createAcl()
                ClientDoc->>Docbase: save()
            else Object already exists
                Note over Handlers: Skip creation (Idempotent)
            end
        end

        alt Core Phase Succeeds
            Controller->>ClientDoc: commitTransaction()
            Note over Controller, ClientDoc: Core modifications saved
            
            rect rgb(255, 250, 240)
                note right of Controller: Phase 2: Schema (Order >= 5)
                Controller->>Handlers: apply(definition) (Order 5 and 6)
                Handlers->>ClientDoc: exists(type, name)
                ClientDoc-->>Handlers: Exists check status
                alt Schema does NOT exist
                    Handlers->>ClientDoc: createPicklist() / createType()
                    ClientDoc->>Docbase: DQL schema execution (REGISTER / CREATE TYPE)
                else Schema already exists
                    Note over Handlers: Skip creation (Idempotent)
                end
            end
            
            Controller-->>Client: Return status: SUCCESS
            
        else Core Phase Fails (Throws Exception)
            Controller->>ClientDoc: rollbackTransaction()
            Note over Controller, ClientDoc: Aborts changes made in Phase 1
            Controller-->>Client: Return status: FAILED (with error message)
        end
    end
```

## Step-by-Step Apply Stages

### Stage 1: Validation Gateway
Before performing any structural writes, the payload is validated using the `ValidationService`. If validation errors exist, the flow aborts immediately and returns a status of `"FAILED"` alongside the errors.

### Stage 2: Transactional Core Phase (Order 1 to 4)
The service starts a transaction context using DFC's `IDfSessionManager.beginTransaction()`. The following handlers are executed sequentially:
1. **GroupHandler** (`Order(1)`): Creates custom groups (`dm_group`).
2. **ACLHandler** (`Order(2)`): Creates custom permission lists (`dm_acl`).
3. **CabinetHandler** (`Order(3)`): Creates the base cabinet (`dm_cabinet`).
4. **FolderHandler** (`Order(4)`): Creates the directory hierarchy recursively (`dm_folder`).

* **Idempotency Check**: Each handler verifies whether the resource already exists in the repository using the `exists(...)` query before invoking creation. If it exists, it is skipped.
* **Transactional Security**: If any handler in this stage throws an exception, the entire transaction is rolled back, preventing half-onboarded database catalog states.

### Stage 3: Structural Schema Phase (Order 5 and 6)
Once Phase 2 succeeds, the core changes are committed via `commitTransaction()`. The service then executes non-transactional handlers:
5. **PicklistHandler** (`Order(5)`): 
   - Compiles database table creation: `CREATE TABLE IF NOT EXISTS <name> ...` to prevent transaction-invalidating RDBMS exceptions.
   - Registers table: `REGISTER TABLE dm_dbo.<name> ...` using DQL.
   - Gives full permissions: `UPDATE dm_registered OBJECTS SET owner_table_permit = 15, SET group_table_permit = 15, SET world_table_permit = 15 WHERE object_name = '<name>'`
   - Populates values via SQL.
6. **TypeHandler** (`Order(6)`):
   - Generates and executes a DQL `CREATE TYPE` statement matching DTO attribute mappings.

*Note: These steps are excluded from DFC transactions because Documentum prohibits running Data Dictionary modifications (which commit RDBMS structures) inside an explicit open transaction.*

