package util;

import model.CareerProfile;
import model.CareerMilestone;
import model.Skill;
import model.Experience;

import java.util.ArrayList;
import java.util.List;

public final class CareerProgressionEngine {
    private CareerProgressionEngine() {}

    private static final int PROFICIENT = 3;
    private static final double READY_SCORE = 80.0;

    public static List<CareerMilestone> buildRoadmap(CareerProfile target, List<Skill> skills, List<Experience> exps, int certCount, double matchScore) {
        List<CareerMilestone> roadmap = new ArrayList<>();
        if (target == null) 
        	return roadmap;

        String[] required = target.getRequiredSkillList();

        for (String req : required) {
            int level = skillLevel(skills, req);
            String status;
            if (level >= PROFICIENT)      status = CareerMilestone.UNLOCKED;
            else if (level > 0)           status = CareerMilestone.IN_PROGRESS;
            else                          status = CareerMilestone.LOCKED;
            roadmap.add(new CareerMilestone(
                    req + " Proficiency",
                    req + " proficiency level >= 3",
                    status,
                    req + " Specialist"));
        }

        boolean internship = false, anyExperience = !exps.isEmpty();
        for (Experience e : exps) {
            if ("Internship".equalsIgnoreCase(e.getExperienceType()) && e.getDurationMonths() > 0) {
                internship = true; 
                break;
            }
        }
        String expStatus = internship ? CareerMilestone.UNLOCKED : (anyExperience ? CareerMilestone.IN_PROGRESS : CareerMilestone.LOCKED);
        roadmap.add(new CareerMilestone(
                "Industry Exposure",
                "Complete an internship",
                expStatus,
                "Internship Experience"));

        boolean allSkills = true;
        for (String req : required) {
            if (skillLevel(skills, req) < PROFICIENT) {
            	allSkills = false;
            	break;
            }
        }
        String finalStatus;
        if (allSkills && matchScore >= READY_SCORE)      
        	finalStatus = CareerMilestone.UNLOCKED;
        else if (allSkills || matchScore >= 50)          
        	finalStatus = CareerMilestone.IN_PROGRESS;
        else                                             
        	finalStatus = CareerMilestone.LOCKED;
        
        roadmap.add(new CareerMilestone(
                target.getTitle() + " Ready", "All required skills + Career Match >= 80%",
                finalStatus,
                target.getTitle() + " Ready"));

        return roadmap;
    }

    private static int skillLevel(List<Skill> skills, String name) {
        int best = 0;
        for (Skill s : skills) {
            if (s.getSkillName() != null && s.getSkillName().trim().equalsIgnoreCase(name.trim())) {
                best = Math.max(best, s.getProficiencyLevel());
            }
        }
        return best;
    }

    public static int unlockedCount(List<CareerMilestone> roadmap) {
        int n = 0;
        for (CareerMilestone m : roadmap) 
        	if (m.isUnlocked()) 
        		n++;
        return n;
    }

    public static int progressPercent(List<CareerMilestone> roadmap) {
        if (roadmap.isEmpty()) 
        	return 0;
        return (int) Math.round((unlockedCount(roadmap) * 100.0) / roadmap.size());
    }

    public static String stageLabel(int percent) {
        if (percent >= 100) 
        	return "Industry Ready Stage (100%)";
        if (percent >= 75)  
        	return "Professional Stage (75%)";
        if (percent >= 50)  
        	return "Development Stage (50%)";
        if (percent >= 25)  
        	return "Foundation Stage (25%)";
        return "Getting Started (0%)";
    }
}
