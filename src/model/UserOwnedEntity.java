package model;

public abstract class UserOwnedEntity {
    protected int userId;
    protected int isDeleted;

    public UserOwnedEntity() {}

    public UserOwnedEntity(int userId, int isDeleted) {
        this.userId = userId;
        this.isDeleted = isDeleted;
    }

    public int getUserId() { 
    	return userId; 
	}
    
    public void setUserId(int userId) { 
    	this.userId = userId; 
	}

    public int getIsDeleted() { 
    	return isDeleted; 
	}
    
    public void setIsDeleted(int isDeleted) { 
    	this.isDeleted = isDeleted; 
	}
    
    public boolean isActive() { 
    	return isDeleted == 0; 
	}
    
    public abstract String getSummary();
}
