# Method Reference Guide

This document describes every method in the Documentum Onboarding Validation project. Each description explains what the method does, what rules it validates, and provides a real-world example in layman's terms.

---

## 1. Web Controller
### [ValidateController.java](/src/main/java/com/tools/documentum/onboarding/api/ValidateController.java)

#### `validate(String jsonInput)`
* **Description**: The entrance gate for validation requests. It takes the raw JSON text from a POST request, deserializes it into Java objects, and passes it to the `ValidationService`.
* **Validation Rules**:
  * Returns an error if the input JSON is structurally invalid (e.g., missing a comma or quote).
* **Layman Example**: Imagine an inspector at a gate who reads your blueprint file. If the file is corrupted, the gatekeeper hands it back immediately with an "Invalid File" note.

---

## 2. Orchestration Service
### [ValidationService.java](/src/main/java/com/tools/documentum/onboarding/service/ValidationService.java)

#### `validate(ApplicationDefinition definition)`
* **Description**: Coordinates the validation and builds the structured plan. It loops through all registered validators, executes them, collects any errors, and if valid, queries the Docbase to construct a structured `plan` (`ApplicationDefinition`) containing only the missing resources.
* **Validation Rules**:
  * Tracks how long the validation takes.
  * Catches any unexpected crashes in validator classes so the server stays online.
  * Queries `DocumentumClient` to filter out existing groups, ACLs, cabinets, folders, picklists, and types.
* **Layman Example**: A lead inspector who walks around a construction site, asks 8 sub-inspectors to check their areas, compiles their notes into a single report, and then checks the warehouse to list only the materials that are missing and need to be ordered.

---

## 3. Core Validators
These classes implement the `OnboardingValidator` interface and define a single `validate` method.

### [ApplicationValidator.java](/src/main/java/com/tools/documentum/onboarding/validator/ApplicationValidator.java)
#### `validate(ApplicationDefinition definition)`
* **What it validates**: Core application information block and payload schema version.
* **Rules**:
  * `version` represents the JSON schema version and cannot be null or empty.
  * `application` metadata block must be defined.
  * `application.name` and `application.owner` cannot be null or empty.
* **Layman Example**: Checking that the cover sheet of a project blueprint contains the title, schema version number, and name of the architect.

### [CabinetValidator.java](/src/main/java/com/tools/documentum/onboarding/validator/CabinetValidator.java)
#### `validate(ApplicationDefinition definition)`
* **What it validates**: Cabinet definitions.
* **Rules**:
  * Cabinet name must consist of **uppercase alphabets only** (e.g. `POC` or `TRACS`).
  * Cabinet name must not exceed the maximum allowed length of 255 characters.
  * The cabinet must not already exist in the Documentum repository.
* **Layman Example**: Verifying that a new filing cabinet's name label has only capital letters (no numbers or spaces) and does not exceed 255 characters, and that a cabinet with that label is not already in the room.

### [FolderValidator.java](/src/main/java/com/tools/documentum/onboarding/validator/FolderValidator.java)
#### `validate(ApplicationDefinition definition)`
* **What it validates**: Folder paths to be created.
* **Rules**:
  * Folder paths must start with a forward slash (`/`).
  * The paths must reside under the cabinet path (e.g. if the cabinet is `POC`, paths must start with `/POC/`).
  * Path folders must have alphanumeric characters, underscores, hyphens, and ampersands (`_`, `-`, `&`) only.
  * Each folder component name must not exceed 255 characters.
  * No duplicate folder paths are allowed in the input list.
  * Folders must not already exist in the Documentum repository.
* **Layman Example**: Ensuring that directories are named correctly (e.g. `/POC/Incoming`), that each part (like `Incoming`) is under 255 characters, that you haven't declared `/POC/Incoming` twice in the checklist, and that none of those folders already exist in the records office.

### [GroupValidator.java](/src/main/java/com/tools/documentum/onboarding/validator/GroupValidator.java)
#### `validate(ApplicationDefinition definition)`
* **What it validates**: Group definitions.
* **Rules**:
  * Group names must contain only alphabets, numbers, and underscores (`_`). Case insensitive.
  * Group names must not exceed the maximum allowed length of 32 characters.
  * No two groups in the payload can have the same name.
  * The group must not already exist in the Documentum repository.
* **Layman Example**: Verifying that group names (like `TRACS_ADMIN`) do not contain hyphens or spaces, do not exceed 32 characters, that you didn't define `TRACS_ADMIN` twice, and that the group isn't already registered in the system.

### [AclValidator.java](/src/main/java/com/tools/documentum/onboarding/validator/AclValidator.java)
#### `validate(ApplicationDefinition definition)`
* **What it validates**: Access Control List (ACL) names.
* **Rules**:
  * ACL names must contain only alphabets, numbers, and underscores (`_`).
  * ACL names must not exceed the maximum allowed length of 32 characters.
  * No two ACLs in the payload can have the same name.
  * The ACL must not already exist in the Documentum repository.
* **Layman Example**: Verifying that access lists (like `TRACS_ADMIN_ACL`) are named correctly, do not exceed 32 characters, are not duplicates, and do not already exist.

### [PicklistValidator.java](/src/main/java/com/tools/documentum/onboarding/validator/PicklistValidator.java)
#### `validate(ApplicationDefinition definition)`
* **What it validates**: Picklist (lookup table) definitions.
* **Rules**:
  * Picklist names cannot be empty.
  * Picklist names must not exceed the maximum allowed length of 32 characters.
  * No two picklists in the payload can have the same name.
  * The database tables registered for the picklist must not already exist in Documentum catalog `dm_registered`.
* **Layman Example**: Checking that picklist names (like `tracs_document_category`) are not empty, do not exceed 32 characters, you didn't define a category list twice, and that the registration catalog does not already have a table with that name.

### [TypeValidator.java](/src/main/java/com/tools/documentum/onboarding/validator/TypeValidator.java)
#### `validate(ApplicationDefinition definition)`
* **What it validates**: Custom Documentum Type schemas.
* **Rules**:
  * Custom type name must be lowercase and underscores only (e.g. `tracs_document`).
  * Custom type name must not exceed the maximum allowed length of 32 characters.
  * The custom type must not already exist.
  * The `supertype` must exist in the Docbase (e.g. `dm_document` is valid).
  * Attribute names must be lowercase and underscores only (e.g. `document_category`).
  * Attribute names must not exceed the maximum allowed length of 32 characters.
  * Attribute names must be unique within the same type.
  * The attribute `mandatory` flag must be explicitly declared as `true` or `false` (cannot be omitted/null).
* **Layman Example**: Ensuring that a custom data card and its attribute fields are named in lowercase, inherit from a real card type (like `dm_document`), do not exceed 32 characters, have no duplicate attribute slots, and clearly list whether each field is mandatory (`true` or `false`).

### [AclRuleValidator.java](/src/main/java/com/tools/documentum/onboarding/validator/AclRuleValidator.java)
#### `validate(ApplicationDefinition definition)`
* **What it validates**: ACL assignment rule definitions.
* **Rules**:
  * Rule names must be alphanumeric and underscores only.
  * Rule names must not exceed the maximum allowed length of 32 characters.
  * No two rules in the payload can have the same `ruleName`.
  * The referenced group, ACL, and custom type must be defined within the input payload (or target type is `dm_document`).
  * The wildcard folder pattern must start with `/` and its base path (e.g., `/TRACS` for `/TRACS/*`) must either be the cabinet path or be defined in the input folders list.
* **Layman Example**: Checking that you didn't name two permission rules the same, that the rule name is under 32 characters, and that each rule references a real folder path (like `/TRACS/Incoming/*`), a group that is defined in the input (like `TRACS_ADMIN`), and an ACL in the input (like `TRACS_ADMIN_ACL`).

---

## 4. Documentum DFC Database Client
### [DfcDocumentumClient.java](/src/main/java/com/tools/documentum/onboarding/documentum/DfcDocumentumClient.java)

#### `init()`
* **Description**: Initializes the Documentum DFC session manager using username, docbase, and a **decrypted** password retrieved dynamically using DFC's `RegistryPasswordUtils.decrypt(password)`.

#### `exists(String type, String name)`
* **Description**: Queries the Documentum Docbase using DFC and DQL (Documentum Query Language) to verify whether a specific object exists.
* **Types handled**:
  * `CABINET` and `FOLDER`: Calls `session.getFolderByPath(name)`.
  * `GROUP`: Executes DQL query against `dm_group`.
  * `ACL`: Executes DQL query against `dm_acl`.
  * `TYPE`: Executes DQL query against `dm_type`.
  * `PICKLIST`: Executes DQL query against `dm_registered` table definitions.
* **Layman Example**: Dialing the registry office to ask: "Does a cabinet named `/POC` exist in the building?" or "Is there a group registered as `TRACS_ADMIN`?"

#### `executeDqlCount(IDfSession session, String dql)`
* **Description**: Helper method that compiles a DQL query, runs it, reads the first row, and returns a count (1 or 0) indicating whether records match. It ensures database collections are closed safely.
* **Layman Example**: Submitting a search query to the records office database and returning `1` if a record is found, or `0` if empty, while making sure the search transaction is cleanly closed.

---

## 5. Utilities
### [ValidationUtils.java](/src/main/java/com/tools/documentum/onboarding/util/ValidationUtils.java)

#### `isNullOrEmpty(String str)`
* **Description**: Utility method to check if a text string is either missing (`null`), empty (`""`), or consists only of whitespace (e.g., `"   "`).
* **Layman Example**: Checking if a line on a form is blank.

#### `matchesPattern(String str, String regex)`
* **Description**: Helper to match a text string against a regex naming standard pattern.
* **Layman Example**: Checking if a phone number or ID matches the exact layout format required (e.g., letters-only or numbers-only).

#### `isLengthValid(String str, int maxLength)`
* **Description**: Helper to check if a string length does not exceed a specified maximum limit.
* **Layman Example**: Checking if a word fits on a pre-printed sticker of a certain length limit.

---

## 6. Apply Orchestration Service
### [ApplyService.java](/src/main/java/com/tools/documentum/onboarding/service/ApplyService.java)

#### `apply(ApplicationDefinition definition)`
* **Description**: Orchestrates the sequential creation of all onboarded repository resources. It splits execution into a transactional core phase (Order < 5) and a non-transactional structural phase (Order >= 5) to comply with Documentum constraints.
* **Rules**:
  - Automatically runs `ValidationService.validate` on the payload first; aborts and fails if invalid.
  - Wraps the core handlers inside a single transaction and executes a rollback if any of those handlers fail.
* **Layman Example**: A project developer who orders the builders to construct the frame, walls, and roof (Phase 1) inside a secure contract. Once the core house is successfully built and inspected, they separately bring in the utility companies to hook up electricity and gas (Phase 2), which cannot be rolled back under the same contract.

---

## 7. Apply Handlers
These classes implement the `ApplyHandler` interface, are ordered using Spring `@Order` annotations, and execute the actual resource creation.

### [GroupHandler.java](/src/main/java/com/tools/documentum/onboarding/handler/GroupHandler.java) (`Order 1`)
* **Role**: Checks if a group name exists in the Docbase; if not, triggers the creation of the custom `dm_group`.

### [ACLHandler.java](/src/main/java/com/tools/documentum/onboarding/handler/ACLHandler.java) (`Order 2`)
* **Role**: Checks if an ACL exists; if not, triggers the creation of the custom `dm_acl`.

### [CabinetHandler.java](/src/main/java/com/tools/documentum/onboarding/handler/CabinetHandler.java) (`Order 3`)
* **Role**: Checks if the cabinet path exists; if not, triggers the creation of the `dm_cabinet` object.

### [FolderHandler.java](/src/main/java/com/tools/documentum/onboarding/handler/FolderHandler.java) (`Order 4`)
* **Role**: Iterates through paths and checks if the folders exist; if not, creates the custom folder nodes under their respective parent path.

### [PicklistHandler.java](/src/main/java/com/tools/documentum/onboarding/handler/PicklistHandler.java) (`Order 5`)
* **Role**: Checks if a picklist exists in `dm_registered`; if not, triggers table registration and populates the RDBMS lookup rows.

### [TypeHandler.java](/src/main/java/com/tools/documentum/onboarding/handler/TypeHandler.java) (`Order 6`)
* **Role**: Checks if a custom type exists in `dm_type`; if not, triggers custom metadata type definition.

---

## 8. Documentum DFC Database Client Additions
### [DfcDocumentumClient.java](/src/main/java/com/tools/documentum/onboarding/documentum/DfcDocumentumClient.java)

#### `beginTransaction()`, `commitTransaction()`, `rollbackTransaction()`
* **Description**: Lifecycle methods that direct DFC's thread-safe `sessionManager` to start, commit, or abort the current database transaction block.

#### `createCabinet(String name)`
* **Description**: Instantiates a DFC object of type `dm_cabinet` (cast to `IDfFolder`), sets its object name, and calls `save()`.

#### `createFolder(String path)`
* **Description**: Parses a folder path, retrieves its parent folder using `getFolderByPath(...)`, instantiates a `dm_folder` object, links it to its parent via `.link(...)`, and calls `save()`.

#### `createGroup(String name, String description)`
* **Description**: Instantiates an `IDfGroup` object, sets its `group_name` and `description`, and calls `save()`.

#### `createAcl(String name, String description)`
* **Description**: Instantiates an `IDfACL` object, sets its `object_name` and `description`, and calls `save()`.

#### `createPicklist(String name, List<PicklistValue> values)`
* **Description**: 
  1. Creates the physical database table using SQL DDL `CREATE TABLE IF NOT EXISTS ...` via DQL administration commands.
  2. Registers the table in Documentum utilizing DQL `REGISTER TABLE dm_dbo.<name> (value_code char(255), display_value char(255))`.
  3. Updates registered table permissions using DQL `UPDATE dm_registered OBJECTS SET owner_table_permit = 15, SET group_table_permit = 15, SET world_table_permit = 15 WHERE object_name = '<name>'`.
  4. Inserts all picklist value rows into the table via SQL INSERT statements.

#### `createType(TypeDefinition type)`
* **Description**: Maps Java attributes to DQL database types, constructs a DQL `CREATE TYPE` statement, and executes it to register the custom schema type in Documentum.

