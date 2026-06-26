package util;

import model.User;
import model.CareerProfile;
import model.Skill;
import model.Experience;
import model.Certification;
import model.CareerMilestone;
import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.Paragraph;
import org.openpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import java.util.List;

public class PDFGenerator {

    private static final Font TITLE   = new Font(Font.HELVETICA, 18, Font.BOLD);
    private static final Font SECTION = new Font(Font.HELVETICA, 14, Font.BOLD);
    private static final Font BODY    = new Font(Font.HELVETICA, 12, Font.NORMAL);

    public static boolean generateCareerRoadmap(String filePath, User user, CareerProfile target, double readinessScore, List<Skill> skills,
                                                List<Experience> exps, List<Certification> certs, List<CareerMilestone> roadmap, List<String> missingSkills) {
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            // Header
            document.add(new Paragraph("CareerReady - Student Career Roadmap Report", TITLE));
            document.add(new Paragraph(" "));

            // 1. Student profile
            document.add(new Paragraph("1. Student Profile", SECTION));
            document.add(new Paragraph("Name: " + user.getFullName(), BODY));
            document.add(new Paragraph("Email: " + safe(user.getEmail()), BODY));
            document.add(new Paragraph("Course: " + safe(user.getCourse()), BODY));
            document.add(new Paragraph("Year of Study: " + user.getCurrentYear() + "   |   CGPA: " + String.format("%.2f", user.getCgpa()), BODY));
            document.add(new Paragraph(" "));

            // 2. Target career
            document.add(new Paragraph("2. Target Career", SECTION));
            if (target != null) {
                document.add(new Paragraph("Selected Track: " + target.getTitle(), BODY));
                document.add(new Paragraph("Required Skills: " + target.getRequiredSkills(), BODY));
            } else {
                document.add(new Paragraph("No target career selected.", BODY));
            }
            document.add(new Paragraph(" "));

            // 3. Career match score
            document.add(new Paragraph("3. Career Match Score", SECTION));
            String forCareer = (target != null) ? " for " + target.getTitle() : "";
            document.add(new Paragraph(String.format("Match%s: %.2f%% (%s)", forCareer, readinessScore, ReadinessCalculator.getRatingTier(readinessScore)), BODY));
            document.add(new Paragraph(" "));

            // 4. Skill analysis
            document.add(new Paragraph("4. Skill Analysis", SECTION));
            if (skills.isEmpty()) {
                document.add(new Paragraph("No skills logged.", BODY));
            } else {
                for (Skill s : skills) {
                    document.add(new Paragraph("- " + s.getSummary(), BODY));
                }
            }
            if (missingSkills != null && !missingSkills.isEmpty()) {
                document.add(new Paragraph("Missing Skills: " + String.join(", ", missingSkills), BODY));
            } else {
                document.add(new Paragraph("Missing Skills: None - all target skills met.", BODY));
            }
            document.add(new Paragraph(" "));

            // 5. Experience summary
            document.add(new Paragraph("5. Experience Summary", SECTION));
            if (exps.isEmpty()) {
                document.add(new Paragraph("No experiences logged.", BODY));
            } else {
                for (Experience e : exps) document.add(new Paragraph("- " + e.getSummary(), BODY));
            }
            document.add(new Paragraph(" "));

            // 6. Certification summary
            document.add(new Paragraph("6. Certification Summary", SECTION));
            if (certs.isEmpty()) {
                document.add(new Paragraph("No certifications logged.", BODY));
            } else {
                for (Certification c : certs) document.add(new Paragraph("- " + c.getSummary(), BODY));
            }
            document.add(new Paragraph(" "));

            // 7. Career progression
            document.add(new Paragraph("7. Career Progression", SECTION));
            int unlocked = CareerProgressionEngine.unlockedCount(roadmap);
            int total = roadmap.size();
            int pct = CareerProgressionEngine.progressPercent(roadmap);
            document.add(new Paragraph("Stage: " + CareerProgressionEngine.stageLabel(pct), BODY));
            document.add(new Paragraph("Milestones unlocked: " + unlocked + "/" + total + " (" + pct + "%)", BODY));
            for (CareerMilestone m : roadmap) {
                document.add(new Paragraph("- [" + m.getStatus() + "] " + m.getName()
                        + " (" + m.getRequirement() + ")", BODY));
            }
            document.add(new Paragraph(" "));

            // 8. Recommendation
            document.add(new Paragraph("8. Recommendations", SECTION));
            if (missingSkills != null && !missingSkills.isEmpty()) {
                for (String skill : missingSkills) {
                    document.add(new Paragraph("- Complete a course / training to acquire: " + skill, BODY));
                }
            } else {
                document.add(new Paragraph("- Keep your skills current and pursue advanced certifications.", BODY));
            }
            if (certs.size() < 2) {
                document.add(new Paragraph("- Earn at least 2 professional certifications to boost readiness.", BODY));
            }

            document.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static String safe(String s) { 
    	return (s == null || s.isEmpty()) ? "-" : s; 
	}
}
