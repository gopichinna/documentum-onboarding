package com.tools.documentum.onboarding.dto;

import java.util.*; 

/**
 * {
  "version": "1.0",

  "application": {
    "name": "TRACS",
    "description": "Track and Records Management System",
    "owner": "Records Team"
  },

  "cabinet": {
    "name": "TRACS"
  },

  "folders": [
    {
      "path": "/TRACS/Incoming"
    },
    {
      "path": "/TRACS/Active"
    },
    {
      "path": "/TRACS/Archive"
    }
  ],

  "groups": [
    {
      "name": "TRACS_ADMIN",
      "description": "Application administrators"
    },
    {
      "name": "TRACS_USER",
      "description": "Application users"
    }
  ],

  "acls": [
    {
      "name": "TRACS_ADMIN_ACL",
      "description": "Administrative access"
    },
    {
      "name": "TRACS_USER_ACL",
      "description": "User access"
    }
  ],

  "aclRules": [
    {
      "ruleName": "ADMIN_RULE",
      "group": "TRACS_ADMIN",
      "acl": "TRACS_ADMIN_ACL",
      "targetType": "tracs_document",
      "folderPattern": "/TRACS/*"
    },
    {
      "ruleName": "USER_RULE",
      "group": "TRACS_USER",
      "acl": "TRACS_USER_ACL",
      "targetType": "tracs_document",
      "folderPattern": "/TRACS/Active/*"
    }
  ],

  "picklists": [
    {
      "name": "tracs_document_category",
      "data": [
        {
          "value": "Official Sensitive",
          "display": "Official Sensitive"
        },
        {
          "value": "Restricted",
          "display": "Restricted"
        },
        {
          "value": "Public",
          "display": "Public"
        }
      ]
    },
    {
      "name": "tracs_document_status",
      "data": [
        {
          "value": "Draft",
          "display": "Draft"
        },
        {
          "value": "Approved",
          "display": "Approved"
        },
        {
          "value": "Archived",
          "display": "Archived"
        }
      ]
    }
  ],

  "types": [
    {
      "name": "tracs_document",
      "supertype": "dm_document",
      "defaultAcl": "TRACS_USER_ACL",

      "attributes": [
        {
          "name": "document_category",
          "label": "Document Category",
          "datatype": "string",
          "length": 100,
          "picklist": "tracs_document_category",
          "mandatory": true
        },
        {
          "name": "document_status",
          "label": "Document Status",
          "datatype": "string",
          "length": 50,
          "picklist": "tracs_document_status",
          "mandatory": true
        },
        {
          "name": "business_unit",
          "label": "Business Unit",
          "datatype": "string",
          "length": 100,
          "mandatory": false
        }
      ]
    }
  ]
}
 * ApplicationDefinition
 */

public class ApplicationDefinition{ 
    public String version; 
    
    public ApplicationInfo application;
    
    public CabinetInfo cabinet;
    
    public List<FolderDefinition> folders;
    
    public List<ACLDefinition> acls;
    
    public List<GroupDefinition> groups; 
    
    public List<ACLRuleDefinition> aclRules; 
    
    public List<PicklistDefinition> picklists; 
    
    public List<TypeDefinition> types; 

}