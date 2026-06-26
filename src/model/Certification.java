package model;

public class Certification extends UserOwnedEntity {
    private int certId;
    private String certName;
    private String issueDate;

    public Certification() {}

    public Certification(int certId, int userId, String certName, String issueDate, int isDeleted) {
        super(userId, isDeleted);
        this.certId = certId;
        this.certName = certName;
        this.issueDate = issueDate;
    }

    public int getCertId() { 
    	return certId; 
	}
    
    public void setCertId(int certId) { 
    	this.certId = certId; 
	}

    public String getCertName() { 
    	return certName; 
    }
    
    public void setCertName(String certName) { 
    	this.certName = certName; 
    }

    public String getIssueDate() { 
    	return issueDate; 
    }
    
    public void setIssueDate(String issueDate) { 
    	this.issueDate = issueDate; 
	}

    @Override
    public String getSummary() {
        return certName + " (Issued: " + issueDate + ")";
    }
}
