package model;

public class CareerMilestone {
    public static final String LOCKED      = "Locked";
    public static final String IN_PROGRESS = "In Progress";
    public static final String UNLOCKED    = "Unlocked";

    private final String name;
    private final String requirement;
    private final String status;
    private final String badge;

    public CareerMilestone(String name, String requirement, String status, String badge) {
        this.name = name;
        this.requirement = requirement;
        this.status = status;
        this.badge = badge;
    }

    public String getName() {
    	return name; 
	}
    
    public String getRequirement() { 
    	return requirement; 
	}
    
    public String getStatus() { 
    	return status; 
	}
    
    public String getBadge() { 
    	return badge; 
	}

    public boolean isUnlocked() { 
    	return UNLOCKED.equals(status); 
	}
    
    public boolean isInProgress() { 
    	return IN_PROGRESS.equals(status); 
	}
    
    public boolean isLocked() { 
    	return LOCKED.equals(status); 
	}
}
