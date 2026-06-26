package model;

public class User {
    private int userId;
    private String username;
    private String password;
    private String fullName;
    private double cgpa;
    private String email;
    private String course;
    private String faculty;
    private int currentYear;
    private String careerInterest;
    private int isDeleted;

    public User() {}

    public User(int userId, String username, String password, String fullName, double cgpa,
                String email, String course, String faculty, int currentYear, String careerInterest, int isDeleted) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.cgpa = cgpa;
        this.email = email;
        this.course = course;
        this.faculty = faculty;
        this.currentYear = currentYear;
        this.careerInterest = careerInterest;
        this.isDeleted = isDeleted;
    }

    public int getUserId() { 
    	return userId; }
    
    public String getUsername() { 
    	return username; }
    
    public String getPassword() { 
    	return password; }
    
    public String getFullName() { 
    	return fullName; 
	}
    
    public double getCgpa() { 
    	return cgpa; 
	}
    
    public String getEmail() { 
    	return email; 
	}
    
    public String getCourse() { 
    	return course; 
	}
    
    public String getFaculty() { 
    	return faculty; 
	}
    
    public int getCurrentYear() { 
    	return currentYear; 
	}
    
    public String getCareerInterest() { 
    	return careerInterest; 
	}
    
    public int getIsDeleted() { 
    	return isDeleted; 
	}
    

    public void setUserId(int userId) { 
    	this.userId = userId; 
	}
    
    public void setUsername(String username) { 
    	this.username = username; 
	}
    
    public void setPassword(String password) { 
    	this.password = password; 
	}
    
    public void setFullName(String fullName) { 
    	this.fullName = fullName; 
	}
    
    public void setCgpa(double cgpa) { 
    	this.cgpa = cgpa; 
	}
    
    public void setEmail(String email) { 
    	this.email = email; 
	}
    
    public void setCourse(String course) { 
    	this.course = course; 
	}
    
    public void setFaculty(String faculty) { 
    	this.faculty = faculty; 
	}
    
    public void setCurrentYear(int currentYear) { 
    	this.currentYear = currentYear; 
	}
    
    public void setCareerInterest(String careerInterest) { 
    	this.careerInterest = careerInterest; 
	}
    
    public void setIsDeleted(int isDeleted) { 
    	this.isDeleted = isDeleted; 
	}
    
}
