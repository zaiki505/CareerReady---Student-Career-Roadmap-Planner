package model;

public class CareerProfile {
    private int profileId;
    private String title;
    private String requiredSkills;   // comma-separated list
    private double minCgpa;

    public CareerProfile() {}

    public CareerProfile(int profileId, String title, String requiredSkills, double minCgpa) {
        this.profileId = profileId;
        this.title = title;
        this.requiredSkills = requiredSkills;
        this.minCgpa = minCgpa;
    }

    public int getProfileId() { 
    	return profileId; 
	}
    
    public void setProfileId(int profileId) { 
    	this.profileId = profileId; 
	}

    public String getTitle() { 
    	return title; 
	}
    
    public void setTitle(String title) { 
    	this.title = title; 
	}

    public String getRequiredSkills() { 
    	return requiredSkills; 
	}
    
    public void setRequiredSkills(String requiredSkills) { 
    	this.requiredSkills = requiredSkills; 
	}

    public double getMinCgpa() { 
    	return minCgpa; 
	}
    
    public void setMinCgpa(double minCgpa) { 
    	this.minCgpa = minCgpa; 
	}

    public String[] getRequiredSkillList() {
        if (requiredSkills == null || requiredSkills.trim().isEmpty()) {
            return new String[0];
        }
        String[] parts = requiredSkills.split(",");
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }
}
