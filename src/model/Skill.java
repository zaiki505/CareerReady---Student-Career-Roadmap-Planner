package model;

public class Skill extends UserOwnedEntity {
    private int skillId;
    private String skillName;
    private int proficiencyLevel;

    public Skill() {}

    public Skill(int skillId, int userId, String skillName, int proficiencyLevel, int isDeleted) {
        super(userId, isDeleted);
        this.skillId = skillId;
        this.skillName = skillName;
        this.proficiencyLevel = proficiencyLevel;
    }

    public int getSkillId() { 
    	return skillId; 
    }
    
    public void setSkillId(int skillId) { 
    	this.skillId = skillId; 
    }

    public String getSkillName() { 
    	return skillName; 
    }
    
    public void setSkillName(String skillName) { 
    	this.skillName = skillName; 
    }

    public int getProficiencyLevel() { 
    	return proficiencyLevel; 
    }
    
    public void setProficiencyLevel(int proficiencyLevel) { 
    	this.proficiencyLevel = proficiencyLevel; 
    }

    public static String levelLabel(int level) {
        switch (level) {
            case 1:  return "Beginner";
            case 2:  return "Basic";
            case 3:  return "Intermediate";
            case 4:  return "Advanced";
            case 5:  return "Expert";
            default: return "Unknown";
        }
    }

    public String getProficiencyLabel() { 
    	return levelLabel(proficiencyLevel); 
    }

    @Override
    public String getSummary() {
        return skillName + " (" + getProficiencyLabel() + ")";
    }
}
