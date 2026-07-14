package com.tools.documentum.onboarding.documentum;

import com.documentum.fc.client.*;
import com.documentum.fc.common.DfException;
import com.documentum.fc.common.DfLoginInfo;
import com.documentum.fc.common.IDfLoginInfo;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component; 

@Component 
public class DfcDocumentumClient implements DocumentumClient {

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
        loginInfo.setPassword(password);
        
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
            
            if ("GROUP".equalsIgnoreCase(type)) {
                String dql = "select group_name from dm_group where group_name = '" + escapeDql(name) + "'";
                return executeDqlCount(session, dql) > 0;
            } else if ("ACL".equalsIgnoreCase(type)) {
                String dql = "select acl_name from dm_acl where acl_name = '" + escapeDql(name) + "'";
                return executeDqlCount(session, dql) > 0;
            } else if ("TYPE".equalsIgnoreCase(type)) {
                String dql = "select name from dmi_type_info where name = '" + escapeDql(name) + "'";
                return executeDqlCount(session, dql) > 0;
            } else if ("PICKLIST".equalsIgnoreCase(type)) {
                // In Documentum, picklists are often represented by dmi_picklist
                String dql = "select name from dmi_picklist where name = '" + escapeDql(name) + "'";
                return executeDqlCount(session, dql) > 0;
            } else if ("FOLDER".equalsIgnoreCase(type)) {
                IDfFolder folder = session.getFolderByPath(name);
                return folder != null && !"dm_cabinet".equals(folder.getTypeName());
            } else if ("CABINET".equalsIgnoreCase(type)) {
                IDfFolder folder = session.getFolderByPath(name);
                return folder != null && "dm_cabinet".equals(folder.getTypeName());
            }
            
        } catch (DfException e) {
            System.err.println("Error checking existence of " + type + " '" + name + "': " + e.getMessage());
        } finally {
            releaseSession(session);
        }
        return false;
    }

    private String escapeDql(String val) {
        if (val == null) return "";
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