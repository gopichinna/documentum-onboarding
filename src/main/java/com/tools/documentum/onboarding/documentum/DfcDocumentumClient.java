package com.tools.documentum.onboarding.documentum;

import com.documentum.fc.client.*;
import com.documentum.fc.common.DfException;
import com.documentum.fc.common.DfLoginInfo;
import com.documentum.fc.common.IDfLoginInfo;
import com.tools.documentum.onboarding.util.ValidationUtils;
import com.tools.documentum.onboarding.dto.PicklistValue;
import com.tools.documentum.onboarding.dto.TypeDefinition;
import com.tools.documentum.onboarding.dto.AttributeDefinition;
import com.documentum.fc.tools.RegistryPasswordUtils;
import jakarta.annotation.PostConstruct;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DfcDocumentumClient implements DocumentumClient {

    private static final Logger log = LoggerFactory.getLogger(DfcDocumentumClient.class);

    @Value("${documentum.docbase}")
    private String docbase;

    @Value("${documentum.username}")
    private String username;

    @Value("${documentum.password}")
    private String password;

    private IDfSessionManager sessionManager;

    @PostConstruct
    public void init() throws DfException {
        IDfClient client = DfClient.getLocalClient();
        sessionManager = client.newSessionManager();

        IDfLoginInfo loginInfo = new DfLoginInfo();
        loginInfo.setUser(username);
        loginInfo.setPassword(RegistryPasswordUtils.decrypt(password));
        sessionManager.setIdentity(docbase, loginInfo);
    }

    private IDfSession getSession() throws DfException {
        return sessionManager.getSession(docbase);
    }

    private void releaseSession(IDfSession session) {
        if (session != null) {
            sessionManager.release(session);
        }
    }

    @Override
    public void beginTransaction() {
        log.info("Starting DFC transaction...");
        try {
            sessionManager.beginTransaction();
        } catch (DfException e) {
            log.error("Failed to begin DFC transaction: {}", e.getMessage(), e);
            throw new RuntimeException("Could not start Documentum transaction", e);
        }
    }

    @Override
    public void commitTransaction() {
        log.info("Committing DFC transaction...");
        try {
            if (sessionManager.isTransactionActive()) {
                sessionManager.commitTransaction();
            }
            log.info("Successfully committed DFC transaction.");
        } catch (DfException e) {
            log.error("Failed to commit DFC transaction: {}", e.getMessage(), e);
            throw new RuntimeException("Could not commit Documentum transaction: " + e.getMessage(), e);
        }
    }

    @Override
    public void rollbackTransaction() {
        log.info("Rolling back DFC transaction...");
        try {
            if (sessionManager.isTransactionActive()) {
                sessionManager.abortTransaction();
            }
            log.info("Successfully rolled back DFC transaction.");
        } catch (DfException e) {
            log.error("Failed to rollback DFC transaction: {}", e.getMessage(), e);
        }
    }

    @Override
    public boolean exists(String type, String name) {
        IDfSession session = null;
        try {
            session = getSession();

            if (ValidationUtils.TYPE_GROUP.equalsIgnoreCase(type)) {
                String dql = "select group_name from dm_group where lower(group_name) = lower('" + escapeDql(name)
                        + "')";
                return executeDqlCount(session, dql) > 0;
            } else if (ValidationUtils.TYPE_ACL.equalsIgnoreCase(type)) {
                String dql = "select object_name from dm_acl where lower(object_name) = lower('" + escapeDql(name)
                        + "')";
                return executeDqlCount(session, dql) > 0;
            } else if (ValidationUtils.TYPE_TYPE.equalsIgnoreCase(type)) {
                String dql = "select name from dm_type where lower(name) = lower('" + escapeDql(name) + "')";
                return executeDqlCount(session, dql) > 0;
            } else if (ValidationUtils.TYPE_PICKLIST.equalsIgnoreCase(type)) {
                String dql = "select object_name from dm_registered where lower(object_name) = lower('"
                        + escapeDql(name) + "')";
                return executeDqlCount(session, dql) > 0;
            } else if (ValidationUtils.TYPE_FOLDER.equalsIgnoreCase(type)) {
                IDfFolder folder = session.getFolderByPath(name);
                return folder != null && !"dm_cabinet".equals(folder.getTypeName());
            } else if (ValidationUtils.TYPE_CABINET.equalsIgnoreCase(type)) {
                IDfFolder folder = session.getFolderByPath(name);
                return folder != null && "dm_cabinet".equals(folder.getTypeName());
            }

        } catch (DfException e) {
            log.error("Error checking existence of {} '{}': {}", type, name, e.getMessage(), e);
            throw new RuntimeException(
                    "Error checking existence of " + type + " '" + name + "' in Docbase: " + e.getMessage(), e);
        } finally {
            releaseSession(session);
        }
        return false;
    }

    @Override
    public void createCabinet(String name) {
        log.info("Creating cabinet in Docbase: /{}", name);
        IDfSession session = null;
        try {
            session = getSession();
            IDfFolder cabinet = (IDfFolder) session.newObject("dm_cabinet");
            cabinet.setObjectName(name);
            cabinet.save();
            log.info("Successfully created cabinet: /{}", name);
        } catch (DfException e) {
            log.error("Failed to create cabinet '{}': {}", name, e.getMessage(), e);
            throw new RuntimeException("Documentum error during cabinet creation: " + e.getMessage(), e);
        } finally {
            releaseSession(session);
        }
    }

    @Override
    public void createFolder(String path) {
        log.info("Creating folder in Docbase: {}", path);
        int lastSlash = path.lastIndexOf('/');
        if (lastSlash <= 0) {
            throw new IllegalArgumentException("Invalid folder path: " + path);
        }
        String parentPath = path.substring(0, lastSlash);
        String folderName = path.substring(lastSlash + 1);

        IDfSession session = null;
        try {
            session = getSession();
            IDfFolder parent = session.getFolderByPath(parentPath);
            if (parent == null) {
                throw new RuntimeException("Parent folder/cabinet '" + parentPath + "' does not exist.");
            }
            IDfFolder folder = (IDfFolder) session.newObject("dm_folder");
            folder.setObjectName(folderName);
            folder.link(parent.getObjectId().toString());
            folder.save();
            log.info("Successfully created folder: {}", path);
        } catch (DfException e) {
            log.error("Failed to create folder '{}': {}", path, e.getMessage(), e);
            throw new RuntimeException("Documentum error during folder creation: " + e.getMessage(), e);
        } finally {
            releaseSession(session);
        }
    }

    @Override
    public void createGroup(String name, String description) {
        log.info("Creating group in Docbase: {}", name);
        IDfSession session = null;
        try {
            session = getSession();
            IDfGroup group = (IDfGroup) session.newObject("dm_group");
            group.setGroupName(name);
            group.setDescription(description);
            group.save();
            log.info("Successfully created group: {}", name);
        } catch (DfException e) {
            log.error("Failed to create group '{}': {}", name, e.getMessage(), e);
            throw new RuntimeException("Documentum error during group creation: " + e.getMessage(), e);
        } finally {
            releaseSession(session);
        }
    }

    @Override
    public void createAcl(String name, String description) {
        log.info("Creating ACL in Docbase: {}", name);
        IDfSession session = null;
        try {
            session = getSession();
            IDfACL acl = (IDfACL) session.newObject("dm_acl");
            acl.setObjectName(name);
            acl.setDescription(description);
            acl.save();
            log.info("Successfully created ACL: {}", name);
        } catch (DfException e) {
            log.error("Failed to create ACL '{}': {}", name, e.getMessage(), e);
            throw new RuntimeException("Documentum error during ACL creation: " + e.getMessage(), e);
        } finally {
            releaseSession(session);
        }
    }

    @Override
    public void createPicklist(String name, List<PicklistValue> values) {
        log.info("Creating picklist in Docbase (Registered Table): {}", name);
        IDfSession session = null;
        try {
            session = getSession();

            // 1. Create the RDBMS table using EXECUTE exec_sql
            String createTableSql = "EXECUTE exec_sql WITH query='CREATE TABLE IF NOT EXISTS " + name
                    + " (value_code VARCHAR(255), display_value VARCHAR(255))'";
            log.info("Executing table creation SQL: {}", createTableSql);
            try {
                executeDqlQuery(session, createTableSql);
            } catch (DfException e) {
                log.warn("Table creation DDL warning (table might already exist in database): {}", e.getMessage());
            }

            // 2. Register the table in Documentum using DQL REGISTER TABLE
            String registerDql = "REGISTER TABLE dm_dbo." + name + " (value_code char(255), display_value char(255))";
            log.info("Executing DQL to register table: {}", registerDql);
            executeDqlQuery(session, registerDql);
            log.info("Successfully registered table: {}", name);

            // 2.5 Set access permits to 15 (full permissions) for owner, group, and world
            String updatePermitDql = "UPDATE dm_registered OBJECTS"
                    + " SET owner_table_permit = 15,"
                    + " SET group_table_permit = 15,"
                    + " SET world_table_permit = 15"
                    + " WHERE object_name = '" + escapeDql(name) + "'";
            log.info("Executing DQL to update table permits: {}", updatePermitDql);
            executeDqlQuery(session, updatePermitDql);
            log.info("Successfully updated permissions on registered table: {}", name);

            // 3. Populate picklist data
            if (values != null) {
                for (PicklistValue pv : values) {
                    String insertSql = "EXECUTE exec_sql WITH query='INSERT INTO " + name
                            + " (value_code, display_value) VALUES (''"
                            + escapeDql(pv.value) + "'', ''" + escapeDql(pv.display) + "'')'";
                    log.info("Executing insert SQL: {}", insertSql);
                    executeDqlQuery(session, insertSql);
                }
                log.info("Successfully populated picklist data for: {}", name);
            }

        } catch (DfException e) {
            log.error("Failed to create picklist '{}': {}", name, e.getMessage(), e);
            throw new RuntimeException("Documentum error during picklist creation: " + e.getMessage(), e);
        } finally {
            releaseSession(session);
        }
    }

    @Override
    public void createType(TypeDefinition type) {
        log.info("Creating custom type in Docbase: {}", type.name);
        IDfSession session = null;
        try {
            session = getSession();

            // 1. Generate DQL for CREATE TYPE
            StringBuilder sb = new StringBuilder();
            sb.append("CREATE TYPE ").append(type.name);
            if (type.attributes != null && !type.attributes.isEmpty()) {
                sb.append(" (");
                for (int i = 0; i < type.attributes.size(); i++) {
                    AttributeDefinition attr = type.attributes.get(i);
                    sb.append(attr.name).append(" ").append(getDqlDataType(attr));
                    if (i < type.attributes.size() - 1) {
                        sb.append(", ");
                    }
                }
                sb.append(")");
            }
            if (type.supertype != null && !type.supertype.trim().isEmpty()) {
                sb.append(" SUPERTYPE ").append(type.supertype);
            }

            String dql = sb.toString();
            log.info("Executing DQL to create type: {}", dql);
            executeDqlQuery(session, dql);
            log.info("Successfully created custom type: {}", type.name);

            // // 2. Set Default ACL if defined
            // if (type.defaultAcl != null && !type.defaultAcl.trim().isEmpty()) {
            // String aclOwner = session.getDocbaseOwnerName();
            // String alterDql = "ALTER TYPE " + type.name + " SET DEFAULT ACL " +
            // type.defaultAcl + " OWNER "
            // + aclOwner;
            // log.info("Executing DQL to alter type default ACL: {}", alterDql);
            // executeDqlQuery(session, alterDql);
            // log.info("Successfully set default ACL '{}' for type '{}'", type.defaultAcl,
            // type.name);
            // }

        } catch (DfException e) {
            log.error("Failed to create custom type '{}': {}", type.name, e.getMessage(), e);
            throw new RuntimeException("Documentum error during custom type creation: " + e.getMessage(), e);
        } finally {
            releaseSession(session);
        }
    }

    private void executeDqlQuery(IDfSession session, String dql) throws DfException {
        IDfQuery query = new DfQuery();
        query.setDQL(dql);
        IDfCollection col = null;
        try {
            col = query.execute(session, IDfQuery.DF_READ_QUERY);
        } finally {
            if (col != null) {
                col.close();
            }
        }
    }

    private String getDqlDataType(AttributeDefinition attr) {
        String dt = attr.datatype.toLowerCase();
        switch (dt) {
            case "string":
            case "char":
                int len = attr.length != null ? attr.length : 255;
                return "char(" + len + ")";
            case "integer":
            case "int":
                return "integer";
            case "boolean":
            case "bool":
                return "boolean";
            case "double":
            case "float":
                return "double";
            case "time":
            case "date":
                return "time";
            default:
                return "char(255)";
        }
    }

    private String escapeDql(String val) {
        if (val == null)
            return "";
        return val.replace("'", "''");
    }

    private int executeDqlCount(IDfSession session, String dql) throws DfException {
        IDfQuery query = new DfQuery();
        query.setDQL(dql);
        IDfCollection col = null;
        try {
            col = query.execute(session, IDfQuery.DF_READ_QUERY);
            if (col.next()) {
                return 1;
            }
        } finally {
            if (col != null) {
                col.close();
            }
        }
        return 0;
    }
}