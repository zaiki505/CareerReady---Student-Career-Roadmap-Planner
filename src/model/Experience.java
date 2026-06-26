package model;

public class Experience extends UserOwnedEntity {
    private int experienceId;
    private String experienceType;
    private String title;
    private String companyOrganization;
    private int durationMonths;
    private String description;

    public Experience() {}

    public Experience(int experienceId, int userId, String experienceType, String title, String companyOrganization, int durationMonths, 
    		String description, int isDeleted) {
        super(userId, isDeleted);
        this.experienceId = experienceId;
        this.experienceType = experienceType;
        this.title = title;
        this.companyOrganization = companyOrganization;
        this.durationMonths = durationMonths;
        this.description = description;
    }

    public int getExperienceId() { 
    	return experienceId; 
    }
    
    public void setExperienceId(int experienceId) { 
    	this.experienceId = experienceId; 
    }

    public String getExperienceType() { 
    	return experienceType; 
    }
    
    public void setExperienceType(String experienceType) { 
    	this.experienceType = experienceType; 
    }

    public String getTitle() { 
    	return title; 
    }
   
    public void setTitle(String title) { 
    	this.title = title; 
    }

    public String getCompanyOrganization() { 
    	return companyOrganization; 
    }
    
    public void setCompanyOrganization(String companyOrganization) { 
    	this.companyOrganization = companyOrganization; 
    }

    public int getDurationMonths() { 
    	return durationMonths; 
    }
    
    public void setDurationMonths(int durationMonths) { 
    	this.durationMonths = durationMonths; 
    }

    public String getDescription() { 
    	return description; 
    }
    
    public void setDescription(String description) { 
    	this.description = description; 
    }

    @Override
    public String getSummary() {
        return title + " - " + experienceType + " at " + companyOrganization
                + " (" + durationMonths + " months)";
    }
}
