package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import model.User;
import model.CareerProfile;
import model.CareerMilestone;
import api.SkillAPI;
import api.ExperienceAPI;
import api.CertificationAPI;
import api.CareerProfileAPI;
import util.PDFGenerator;
import util.ChartGenerator;
import util.ReadinessCalculator;
import util.CareerAnalyzer;
import util.CareerProgressionEngine;
import java.io.File;
import java.util.List;

public class ReportForm extends JFrame {
    private final User currentUser;
    private final CareerProfile target;
    private final double matchScore;

    private final SkillAPI skillAPI = new SkillAPI();
    private final ExperienceAPI expAPI = new ExperienceAPI();
    private final CertificationAPI certAPI = new CertificationAPI();
    private final CareerProfileAPI profileAPI = new CareerProfileAPI();

    public ReportForm(User user, CareerProfile target, double matchScore) {
        this.currentUser = user;
        this.target = target;
        this.matchScore = matchScore;

        if (target == null) {
            dispose();
            return;
        }

        setTitle("Analytics & Career Report");
        setSize(720, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BG);

        var skills = skillAPI.getActiveSkillsByUser(currentUser.getUserId());
        var exps = expAPI.getActiveExperiencesByUser(currentUser.getUserId());
        var certs = certAPI.getActiveCertificationsByUser(currentUser.getUserId());

        double[] breakdown = ReadinessCalculator.calculateBreakdown(currentUser, target, skills, exps, certs.size());

        List<CareerMilestone> roadmap = CareerProgressionEngine.buildRoadmap(
                target, skills, exps, certs.size(), matchScore);
        int unlocked = CareerProgressionEngine.unlockedCount(roadmap);
        int remaining = roadmap.size() - unlocked;

        List<String> missingSkills = CareerAnalyzer.criticalGaps(target, skills);

        String tier = ReadinessCalculator.getRatingTier(matchScore);
        add(UI.headerBar("Analytics & Report", String.format("%s  -  Match %.0f%% (%s)", target != null ? target.getTitle() : "", matchScore, tier)), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UI.BODY);
        tabs.addTab("Match Composition", ChartGenerator.createReadinessBreakdownChart(breakdown[0], breakdown[1], breakdown[2], breakdown[3]));
        tabs.addTab("Match Trend", ChartGenerator.createReadinessTrendChart(profileAPI.getReadinessHistory(currentUser.getUserId())));
        tabs.addTab("Skill Distribution", ChartGenerator.createSkillDistributionChart(skills));
        tabs.addTab("Career Progression", ChartGenerator.createMilestoneCompletionChart(unlocked, remaining));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(14, 16, 8, 16));
        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton btnPdf = UI.primary("Export PDF Roadmap Report");
        JButton btnClose = UI.ghost("Close");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actions.setOpaque(false);
        actions.add(btnClose);
        actions.add(btnPdf);
        add(actions, BorderLayout.SOUTH);

        btnPdf.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File("CareerReady_Report_" + currentUser.getUsername() + ".pdf"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String savePath = fileChooser.getSelectedFile().getAbsolutePath();
                boolean success = PDFGenerator.generateCareerRoadmap(
                        savePath, currentUser, target, matchScore,
                        skills, exps, certs, roadmap, missingSkills);
                JOptionPane.showMessageDialog(this, success ? "PDF Report successfully generated and saved!" : "Error generating report document.");
            }
        });
        btnClose.addActionListener(e -> dispose());
    }
}
