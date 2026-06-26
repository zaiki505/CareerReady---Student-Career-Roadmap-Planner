package util;

import model.User;
import model.Skill;
import model.Experience;
import model.CareerProfile;
import java.util.List;

// Weighted formula: Skills 40% + Experience 25% + Certifications 20% + CGPA 15%.

public class ReadinessCalculator {

    public static final double WEIGHT_SKILLS = 40.0;
    public static final double WEIGHT_EXPERIENCE = 25.0;
    public static final double WEIGHT_CERTS = 20.0;
    public static final double WEIGHT_CGPA = 15.0;

    private static final int EXPERIENCE_TARGET_MONTHS = 6;  
    private static final int CERT_TARGET_COUNT = 2;         
    private static final double MAX_CGPA = 4.0;

    // [0]=skills (max 40), [1]=experience (max 25), [2]=certs (max 20), [3]=cgpa (max 15).
     
    public static double[] calculateBreakdown(User user, CareerProfile profile, List<Skill> skills, List<Experience> exps, int certCount) {
        // 1. Skill requirement match
        String[] required = profile.getRequiredSkillList();
        int verifiedMatches = 0;
        for (String req : required) {
            for (Skill s : skills) {
                if (s.getSkillName() != null && s.getSkillName().trim().equalsIgnoreCase(req)) {
                    verifiedMatches++;
                    break;
                }
            }
        }
        double skillScore = (required.length > 0) ? ((double) verifiedMatches / required.length) * WEIGHT_SKILLS : 0.0;

        // 2. Professional experience (benchmark 6 months)
        int totalMonths = 0;
        for (Experience exp : exps) totalMonths += exp.getDurationMonths();
        double expScore = Math.min((double) totalMonths / EXPERIENCE_TARGET_MONTHS, 1.0) * WEIGHT_EXPERIENCE;

        // 3. Certifications (benchmark 2 certs)
        double certScore = Math.min((double) certCount / CERT_TARGET_COUNT, 1.0) * WEIGHT_CERTS;

        // 4. CGPA
        double cgpaScore = Math.min(user.getCgpa() / MAX_CGPA, 1.0) * WEIGHT_CGPA;

        return new double[]{ skillScore, expScore, certScore, cgpaScore };
    }

    public static double calculateScore(User user, CareerProfile profile, List<Skill> skills, List<Experience> exps, int certCount) {
        double[] b = calculateBreakdown(user, profile, skills, exps, certCount);
        double total = b[0] + b[1] + b[2] + b[3];
        return Math.min(Math.max(total, 0.0), 100.0);
    }

    public static String getRatingTier(double score) {
        if (score >= 80) return "Excellent";
        if (score >= 60) return "Good";
        if (score >= 40) return "Fair";
        return "Poor";
    }
}
