package com.tools.documentum.onboarding.documentum;

import com.documentum.fc.client.*;
import com.documentum.fc.common.DfException;
import com.documentum.fc.common.DfLoginInfo;
import com.documentum.fc.common.IDfLoginInfo;
import com.tools.documentum.onboarding.util.ValidationUtils;
import com.documentum.fc.tools.RegistryPasswordUtils;
import jakarta.annotation.PostConstruct;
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