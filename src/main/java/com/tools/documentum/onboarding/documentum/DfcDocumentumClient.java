package com.tools.documentum.onboarding.documentum;


import org.springframework.stereotype.Component; 

@Component 
public class DfcDocumentumClient implements DocumentumClient{
     public boolean exists(String t,String n){ 
        return false;
    } 
}