package util;

import model.User;
import model.CareerProfile;
import model.Skill;
import model.Experience;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public final class CareerAnalyzer {
    private CareerAnalyzer() {}

    private static final String[] BASE_SKILLS = {
        "Java", "Python", "C++", "C#", "JavaScript", "SQL", "MySQL", "Git",
        "HTML", "CSS", "Linux", "Communication", "Teamwork", "Problem Solving"
    };

    public static List<String> recommendedSkills(String careerTitle) {
        if (careerTitle == null)
        	return List.of();
        if (careerTitle.equalsIgnoreCase("Network Engineer"))
        	return List.of("Python", "Firewalls", "Routing");
        if (careerTitle.equalsIgnoreCase("Database Administrator"))
        	return List.of("PostgreSQL", "PL/SQL", "Backup & Recovery");
        if (careerTitle.equalsIgnoreCase("Interactive Media Developer"))
        	return List.of("Figma", "Adobe Photoshop", "Animation");
        if (careerTitle.equalsIgnoreCase("Software Developer"))
        	return List.of("Docker", "REST API", "Unit Testing");
        if (careerTitle.equalsIgnoreCase("Game Developer"))
        	return List.of("Blender", "Game Physics", "Shader Programming");
        if (careerTitle.equalsIgnoreCase("Cloud Engineer"))
        	return List.of("Terraform", "CI/CD", "Azure");
        return List.of();
    }

    public static String[] skillCatalog(List<CareerProfile> profiles) {
        TreeSet<String> set = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (String s : BASE_SKILLS) set.add(s);
        if (profiles != null) {
            for (CareerProfile p : profiles) {
                for (String r : p.getRequiredSkillList()) set.add(r);
                set.addAll(recommendedSkills(p.getTitle()));
            }
        }
        return set.toArray(new String[0]);
    }

    private static boolean hasSkill(List<Skill> skills, String name, int minLevel) {
        for (Skill s : skills) {
            if (s.getSkillName() != null && s.getSkillName().trim().equalsIgnoreCase(name.trim())
                    && s.getProficiencyLevel() >= minLevel) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasSkill(List<Skill> skills, String name) {
        return hasSkill(skills, name, 1);
    }

    public static List<String> criticalGaps(CareerProfile target, List<Skill> skills) {
        List<String> missing = new ArrayList<>();
        if (target == null) 
        	return missing;
        for (String req : target.getRequiredSkillList()) {
            if (!hasSkill(skills, req)) missing.add(req);
        }
        return missing;
    }

    public static List<String> recommendedGaps(CareerProfile target, List<Skill> skills) {
        List<String> missing = new ArrayList<>();
        if (target == null) 
        	return missing;
        for (String rec : recommendedSkills(target.getTitle())) {
            if (!hasSkill(skills, rec)) missing.add(rec);
        }
        return missing;
    }

    public static String riskLevel(CareerProfile target, List<Skill> skills) {
        if (target == null) 
        	return "Unknown";
        String[] req = target.getRequiredSkillList();
        if (req.length == 0) 
        	return "Low";
        int missing = criticalGaps(target, skills).size();
        double ratio = (double) missing / req.length;
        if (ratio >= 0.5) 
        	return "High";
        if (ratio > 0.0)  
        	return "Medium";
        return "Low";
    }

    public static LinkedHashMap<String, Double> matchAllCareers(
            User user, List<CareerProfile> profiles, List<Skill> skills, List<Experience> exps, int certCount) {
        List<CareerProfile> sorted = new ArrayList<>(profiles);
        Map<CareerProfile, Double> scores = new java.util.HashMap<>();
        for (CareerProfile p : profiles) {
            scores.put(p, ReadinessCalculator.calculateScore(user, p, skills, exps, certCount));
        }
        sorted.sort((a, b) -> Double.compare(scores.get(b), scores.get(a)));
        LinkedHashMap<String, Double> result = new LinkedHashMap<>();
        for (CareerProfile p : sorted) result.put(p.getTitle(), scores.get(p));
        return result;
    }

    public static List<String> insights(User user, CareerProfile target,
                                        List<Skill> skills, List<Experience> exps, int certCount) {
        List<String> out = new ArrayList<>();
        if (target == null) 
        	return out;

        double[] b = ReadinessCalculator.calculateBreakdown(user, target, skills, exps, certCount);
        double[] ratio = {
            b[0] / ReadinessCalculator.WEIGHT_SKILLS,
            b[1] / ReadinessCalculator.WEIGHT_EXPERIENCE,
            b[2] / ReadinessCalculator.WEIGHT_CERTS,
            b[3] / ReadinessCalculator.WEIGHT_CGPA
        };
        String[] areas = {"Technical Skills", "Industry Experience", "Certifications", "Academic (CGPA)"};

        int strong = 0, weak = 0;
        for (int i = 1; i < ratio.length; i++) {
            if (ratio[i] > ratio[strong]) strong = i;
            if (ratio[i] < ratio[weak]) weak = i;
        }
        if (strong == weak) {
            out.add("All readiness areas are equally scored in your current profile.");
            out.add("Start by adding skills, experiences, and certifications to see personalised insights.");
            return out;
        }
        out.add("Your strongest area is " + areas[strong] + ".");
        out.add("Your weakest area is " + areas[weak] + ".");

        switch (weak) {
            case 0: out.add("Raising your required skills to level 3+ could noticeably improve your match.");
                    break;
            case 1: out.add("Completing an internship could increase your match by up to "
                    + (int) ReadinessCalculator.WEIGHT_EXPERIENCE + "%.");
                    break;
            case 2: out.add("Earning 2 certifications could add up to "
                    + (int) ReadinessCalculator.WEIGHT_CERTS + "% to your match.");
                    break;
            default: out.add("Maintaining a strong CGPA supports your overall readiness.");
        }
        return out;
    }
}
