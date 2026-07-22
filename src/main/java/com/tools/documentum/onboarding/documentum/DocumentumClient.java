package com.tools.documentum.onboarding.documentum;

import java.util.List;
import com.tools.documentum.onboarding.dto.PicklistValue;
import com.tools.documentum.onboarding.dto.TypeDefinition;

public interface DocumentumClient {
    boolean exists(String type, String name);
    void createCabinet(String name);
    void createFolder(String path);
    void createGroup(String name, String description);
    void createAcl(String name, String description);
    void createPicklist(String name, List<PicklistValue> values);
    void createType(TypeDefinition type);
    void beginTransaction();
    void commitTransaction();
    void rollbackTransaction();
}