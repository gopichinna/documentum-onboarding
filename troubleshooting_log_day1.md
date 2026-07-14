# Documentum DFC Integration & Troubleshooting Log — Day 1

This document provides a comprehensive log of all compilation, network routing, dependency, and security-related issues encountered during Day 1 of establishing a remote Documentum DFC connection, along with their root causes and verified resolutions.

---

## 1. Compilation: Undefined Method on `IDfSession`

### Symptom
A compilation error occurred in `DfcDocumentumClient.java`:
```text
cannot find symbol: method getCabinetByPath(java.lang.String)
location: variable session of type com.documentum.fc.client.IDfSession
```

### Cause
In Documentum Foundation Classes (DFC), the `IDfSession` interface does not define a `getCabinetByPath(String)` method. Furthermore, DFC does not define a separate interface for cabinets (there is no `IDfCabinet` interface). Instead, both folders and cabinets are represented by the `IDfFolder` interface, because `dm_cabinet` is a subtype of `dm_folder` in the Documentum content model.

### Resolution
Modified the type-checking logic to use `session.getFolderByPath(name)` for both folders and cabinets, and checked the object type name (`getTypeName()`) to distinguish them:
- **For Cabinets**:
  ```java
  IDfFolder folder = session.getFolderByPath(name);
  return folder != null && "dm_cabinet".equals(folder.getTypeName());
  ```
- **For Folders**:
  ```java
  IDfFolder folder = session.getFolderByPath(name);
  return folder != null && !"dm_cabinet".equals(folder.getTypeName());
  ```

---

## 2. Spring Context: Missing DataSource Autoconfiguration

### Symptom
Running `@SpringBootTest` failed during context loading:
```text
Failed to instantiate [com.zaxxer.hikari.HikariDataSource]: 
Factory method 'dataSource' threw exception with message: Failed to determine a suitable driver class
```

### Cause
The project's `pom.xml` defines `spring-boot-starter-data-jpa`, which triggers Spring Boot to automatically look for database connection properties (like `spring.datasource.url`). Because no database driver or connection strings were defined in `application.properties`, the context boot failed.

### Resolution
1. Added the **H2 database runtime dependency** to `pom.xml` so that Spring Boot can automatically spin up a temporary, in-memory H2 database during tests:
   ```xml
   <dependency>
       <groupId>com.h2database</groupId>
       <artifactId>h2</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```
2. Created a standalone execution test class at `CreateSession.java.bkp` using a standard `public static void main` method to bypass Spring Context loading entirely during quick testing cycles.

---

## 3. Maven: Missing Transitive DFC Dependencies

### Symptom
When running the DFC client standalone, classloading errors occurred:
```text
java.lang.NoClassDefFoundError: org/apache/commons/lang3/builder/ToStringStyle
...
java.lang.NoClassDefFoundError: org/apache/log4j/Category
```

### Cause
The `dfc` dependency in `pom.xml` was installed from a local file repository (`local-repo`). Since the POM in the local repository was generated dynamically, it did not include any of DFC's transitive dependencies, leaving required helper libraries missing from the Maven classpath.

### Resolution
Manually declared `commons-lang3` and `log4j` dependencies in your `pom.xml`:
```xml
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-lang3</artifactId>
</dependency>
<dependency>
    <groupId>log4j</groupId>
    <artifactId>log4j</artifactId>
    <version>1.2.17</version>
</dependency>
```

---

## 4. Classpath: SLF4J Hijacking & ClassCastException

### Symptom
DFC initialization threw a cast exception:
```text
java.lang.ClassCastException: class org.apache.logging.slf4j.SLF4JLoggerContext 
cannot be cast to class org.apache.logging.log4j.core.LoggerContext
```

### Cause
Spring Boot's `log4j-to-slf4j` dependency intercepts Log4j calls and redirects them to SLF4J/Logback. However, the DFC `LoggingConfigurator` expects the actual Log4j 2.x implementation context (`log4j-core`) and throws a `ClassCastException` when it receives an SLF4J context.

### Resolution
1. Excluded `log4j-to-slf4j` from all Spring Boot starter dependencies (web, test, jpa) in `pom.xml`.
2. Added the `log4j-core` dependency to `pom.xml` so that the actual Log4j context implementation is loaded:
   ```xml
   <dependency>
       <groupId>org.apache.logging.log4j</groupId>
       <artifactId>log4j-core</artifactId>
   </dependency>
   ```

---

## 5. JVM: Java 17 Module Access Restrictions (KB0811030)

### Symptom
The application threw a `NullPointerException` during DFC initialization:
```text
java.lang.ExceptionInInitializerError ... 
Caused by: java.lang.NullPointerException: Cannot invoke "com.documentum.fc.client.security.internal.IPublicIdentity.getIdentity()" because "iks" is null
```

### Cause
On Java 17+, the modular system enforces strict encapsulation. The DFC keystore initialization manager (`iks`) uses JDK reflection to generate certificates during startup, calling encapsulated internal APIs such as `sun.security.x509.X509CertInfo`. Because these are encapsulated by default, the initialization failed silently or threw an exception, leaving `iks` as `null` and causing a crash during subsequent lookups (OpenText Knowledge Base article **KB0811030**).

### Resolution
Added JVM parameters to export and open the required internal security packages to unnamed modules.
- **For VS Code Runner**: Updated your workspace's `.vscode/settings.json` to apply these options automatically for local IDE execution:
  ```json
  "java.run.vmArgs": "--add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.lang.invoke=ALL-UNNAMED --add-exports=java.base/sun.security.provider=ALL-UNNAMED --add-exports=java.base/sun.security.pkcs=ALL-UNNAMED --add-exports=java.base/sun.security.x509=ALL-UNNAMED --add-exports=java.base/sun.security.util=ALL-UNNAMED --add-exports=java.base/sun.security.tools.keytool=ALL-UNNAMED"
  ```
- **For Maven Surefire Tests**: Added the configurations to the `maven-surefire-plugin` in your `pom.xml` so that they apply during `mvn test`:
  ```xml
  <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-surefire-plugin</artifactId>
      <configuration>
          <argLine>
              --add-opens=java.base/java.lang=ALL-UNNAMED
              --add-opens=java.base/java.lang.invoke=ALL-UNNAMED
              --add-exports=java.base/sun.security.provider=ALL-UNNAMED
              --add-exports=java.base/sun.security.pkcs=ALL-UNNAMED
              --add-exports=java.base/sun.security.x509=ALL-UNNAMED
              --add-exports=java.base/sun.security.util=ALL-UNNAMED
              --add-exports=java.base/sun.security.tools.keytool=ALL-UNNAMED
          </argLine>
      </configuration>
  </plugin>
  ```

---

## 6. Network: Unreachable Docbase Server (AWS Private Subnet NAT)

### Symptom
DFC successfully queried the Connection Broker, but timed out trying to connect to the Docbase repository itself:
```text
[DFC_SESSION_DOCBASE_UNREACHABLE] Docbase "ecmdev_db" is unreachable
Caused by: java.net.ConnectException: Connection timed out: connect
```

### Cause
The Documentum Content Server runs on an internal AWS subnet with the private IP `172.31.28.118` (hostname `dctmcsdev002`). When the DFC client asks the public Docbroker (`35.177.194.208:1489`) for the repository server details, the Docbroker responds with the internal address: `172.31.28.118:47625` (native TCP) or `172.31.28.118:47626` (secure TCP).
Because DFC extracts the numeric IP address from the reply, it opens a connection directly to `172.31.28.118`. Since your local machine has no network route to that internal subnet, the connection times out. 

### Resolution
1. **Host Mapping**: Added a local `hosts` file entry mapping `dctmcsdev002` to the public IP `35.177.194.208`.
2. **Loopback IP Assignment**: Added the target private IP `172.31.28.118` as a local loopback IP address so that the Windows OS allows local routing for it:
   ```powershell
   netsh interface ipv4 add address "Loopback Pseudo-Interface 1" 172.31.28.118 255.255.255.255
   ```
3. **Port Proxy Redirection**: Configured Windows `netsh` port forwarding to redirect all outbound packets aimed at the private IP `172.31.28.118` on ports `47625`/`47626` to the public AWS IP `35.177.194.208`:
   ```powershell
   netsh interface portproxy add v4tov4 listenaddress=172.31.28.118 listenport=47625 connectaddress=35.177.194.208 connectport=47625
   netsh interface portproxy add v4tov4 listenaddress=172.31.28.118 listenport=47626 connectaddress=35.177.194.208 connectport=47626
   ```
4. **Enforced Native Protocol**: Updated `dfc.properties` to enforce native connections (port `47625`), as the secure port (`47626`) is blocked or disabled:
   ```properties
   dfc.session.secure_connect_default=native
   ```
