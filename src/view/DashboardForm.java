package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;
import model.User;
import model.CareerProfile;
import model.Skill;
import model.Experience;
import model.CareerMilestone;
import api.CareerProfileAPI;
import api.SkillAPI;
import api.ExperienceAPI;
import api.CertificationAPI;
import util.ReadinessCalculator;
import util.CareerAnalyzer;
import util.CareerProgressionEngine;

public class DashboardForm extends JFrame {
    private User currentUser;
    private CareerProfileAPI profileAPI = new CareerProfileAPI();
    private SkillAPI skillAPI = new SkillAPI();
    private ExperienceAPI expAPI = new ExperienceAPI();
    private CertificationAPI certAPI = new CertificationAPI();

    private List<CareerProfile> profilesList;
    private CareerProfile targetProfile;
    private double matchScore = 0.0;

    private JLabel lblWelcome, lblTargetName, lblScoreValue, lblTier, lblRisk, lblStage;
    private JLabel lblSkillCount, lblExpCount, lblCertCount;
    private JProgressBar progressBar;
    private JTextArea txtSkillGap, txtInsights;

    public DashboardForm(User user) {
        this.currentUser = user;
        setTitle("CareerReady Dashboard - " + currentUser.getFullName());
        setSize(940, 720);
        setMinimumSize(new Dimension(880, 660));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BG);

        profilesList = profileAPI.getAllProfiles();

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildNavBar(), BorderLayout.SOUTH);

        refreshAll();
    }

    // --- UI ---

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UI.PRIMARY);
        header.setBorder(new EmptyBorder(14, 22, 14, 22));
        JLabel title = new JLabel("CareerReady");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        lblWelcome = new JLabel(welcomeText(), SwingConstants.RIGHT);
        lblWelcome.setFont(UI.BODY);
        lblWelcome.setForeground(new Color(0xE0F2F1));
        header.add(lblWelcome, BorderLayout.EAST);
        return header;
    }

    private JComponent buildCenter() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(16, 18, 8, 18));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(8, 8, 8, 8);

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.weightx = 1; g.weighty = 0;
        content.add(buildTargetCard(), g);

        g.gridwidth = 1; g.weighty = 1;
        g.gridx = 0; g.gridy = 1; g.weightx = 1.4;
        content.add(buildSkillGapCard(), g);
        g.gridx = 1; g.gridy = 1; g.weightx = 1;
        content.add(buildProgressCard(), g);

        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; g.weightx = 1; g.weighty = 0.5;
        content.add(buildInsightsCard(), g);
        return content;
    }

    private JPanel buildTargetCard() {
        JPanel card = UI.card("Target Career & Career Match");
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);

        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        line.setOpaque(false);
        line.add(UI.label("Target:", UI.BODY_BOLD, UI.TEXT));
        lblTargetName = UI.label("(none)", UI.H2, UI.PRIMARY_DARK);
        line.add(lblTargetName);
        lblRisk = new JLabel("Risk: -");
        lblRisk.setOpaque(true);
        lblRisk.setFont(UI.BODY_BOLD);
        lblRisk.setForeground(Color.WHITE);
        lblRisk.setBorder(new EmptyBorder(3, 10, 3, 10));
        line.add(lblRisk);
        body.add(line, BorderLayout.NORTH);

        JPanel scoreLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        scoreLine.setOpaque(false);
        scoreLine.add(UI.label("Match Score:", UI.H2, UI.TEXT));
        lblScoreValue = new JLabel("--");
        lblScoreValue.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblScoreValue.setForeground(UI.MUTED);
        scoreLine.add(lblScoreValue);
        lblTier = UI.label("Not calculated yet", UI.BODY_BOLD, UI.MUTED);
        scoreLine.add(lblTier);
        body.add(scoreLine, BorderLayout.CENTER);

        JButton btnCalc = UI.primary("Recalculate");
        btnCalc.setToolTipText("Recompute your match for the target career");
        JButton btnRecommend = UI.accent("Recommend a Path");
        btnRecommend.setToolTipText("Compare your match across all careers and find the best fit");
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        btns.setOpaque(false);
        btns.add(btnCalc);
        btns.add(btnRecommend);
        body.add(btns, BorderLayout.SOUTH);

        card.add(body, BorderLayout.CENTER);
        btnCalc.addActionListener(e -> refreshAll());
        btnRecommend.addActionListener(e -> recommendPath());
        return card;
    }

    private JPanel buildSkillGapCard() {
        JPanel card = UI.card("Skill Gap Analyzer");
        txtSkillGap = new JTextArea();
        txtSkillGap.setEditable(false);
        txtSkillGap.setFont(UI.MONO);
        txtSkillGap.setBackground(new Color(0xFAFAFA));
        txtSkillGap.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane sp = new JScrollPane(txtSkillGap);
        sp.setBorder(BorderFactory.createLineBorder(UI.BORDER));
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildProgressCard() {
        JPanel card = UI.card("Your Progress");
        JPanel b = new JPanel();
        b.setOpaque(false);
        b.setLayout(new BoxLayout(b, BoxLayout.Y_AXIS));

        lblSkillCount = stat("Total Skills: 0");
        lblExpCount = stat("Total Experiences: 0");
        lblCertCount = stat("Total Certifications: 0");
        b.add(lblSkillCount); b.add(Box.createVerticalStrut(6));
        b.add(lblExpCount);   b.add(Box.createVerticalStrut(6));
        b.add(lblCertCount);  b.add(Box.createVerticalStrut(14));

        lblStage = UI.label("Stage: -", UI.BODY_BOLD, UI.PRIMARY_DARK);
        lblStage.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.add(lblStage);
        b.add(Box.createVerticalStrut(4));
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(UI.PRIMARY);
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.add(progressBar);
        b.add(Box.createVerticalStrut(8));
        JLabel hint = UI.label("Open \"Career Roadmap\" for full details.", UI.SMALL, UI.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.add(hint);

        card.add(b, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildInsightsCard() {
        JPanel card = UI.card("Career Insights");
        txtInsights = new JTextArea();
        txtInsights.setEditable(false);
        txtInsights.setFont(UI.BODY);
        txtInsights.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane sp = new JScrollPane(txtInsights);
        sp.setBorder(BorderFactory.createLineBorder(UI.BORDER));
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JLabel stat(String t) {
        JLabel l = UI.label(t, UI.BODY, UI.TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JComponent buildNavBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UI.BORDER), new EmptyBorder(10, 18, 10, 18)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton btnSkills = UI.ghost("Skills");
        JButton btnExp = UI.ghost("Experiences");
        JButton btnCerts = UI.ghost("Certifications");
        JButton btnRoadmap = UI.ghost("Career Roadmap");
        JButton btnReports = UI.primary("Analytics & Report");
        JButton btnProfile = UI.ghost("Profile");
        left.add(btnSkills); 
        left.add(btnExp); 
        left.add(btnCerts);
        left.add(btnRoadmap); 
        left.add(btnReports); 
        left.add(btnProfile);
        bar.add(left, BorderLayout.WEST);

        JButton btnLogout = UI.danger("Logout");
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(btnLogout);
        bar.add(right, BorderLayout.EAST);

        btnSkills.addActionListener(e -> openChild(new SkillForm(currentUser)));
        btnExp.addActionListener(e -> openChild(new ExperienceForm(currentUser)));
        btnCerts.addActionListener(e -> openChild(new CertificationForm(currentUser)));
        btnRoadmap.addActionListener(e -> {
            if (targetProfile == null) { 
            	promptSetTarget(); 
            	return; 
        	}
            openChild(new RoadmapForm(currentUser, targetProfile));
        });
        btnReports.addActionListener(e -> openReport());
        btnProfile.addActionListener(e -> openChild(new ProfileForm(currentUser)));
        btnLogout.addActionListener(e -> logout());
        return bar;
    }

    private void openChild(JFrame child) {
        child.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                lblWelcome.setText(welcomeText());
                refreshAll();
            }
        });
        child.setVisible(true);
    }

    private String welcomeText() {
        return "Welcome, " + currentUser.getFullName() + "   |   Course: " + safe(currentUser.getCourse());
    }

    // ---- Logic ----
    private CareerProfile resolveTarget() {
        String interest = currentUser.getCareerInterest();
        if (interest == null) 
        	return null;
        for (CareerProfile p : profilesList) {
            if (p.getTitle().equalsIgnoreCase(interest.trim())) 
            	return p;
        }
        return null;
    }

    private void refreshAll() {
        targetProfile = resolveTarget();

        var skills = skillAPI.getActiveSkillsByUser(currentUser.getUserId());
        var exps = expAPI.getActiveExperiencesByUser(currentUser.getUserId());
        int certCount = certAPI.getActiveCertificationsByUser(currentUser.getUserId()).size();

        lblSkillCount.setText("Total Skills: " + skills.size());
        lblExpCount.setText("Total Experiences: " + exps.size());
        lblCertCount.setText("Total Certifications: " + certCount);

        if (targetProfile == null) {
            lblTargetName.setText("(none - set one in Profile)");
            lblScoreValue.setText("--");
            lblScoreValue.setForeground(UI.MUTED);
            lblTier.setText("Choose a target career to begin");
            lblTier.setForeground(UI.MUTED);
            lblRisk.setText("Risk: -");
            lblRisk.setBackground(UI.MUTED);
            lblStage.setText("Stage: -");
            progressBar.setValue(0);
            txtSkillGap.setText("No target career selected.\n\nClick \"Profile\" and choose a Target Career,\nthen add your skills, experiences and certifications.");
            txtInsights.setText("Set a target career to see personalised insights.");
            return;
        }

        lblTargetName.setText(targetProfile.getTitle());

        // Career match score
        matchScore = ReadinessCalculator.calculateScore(currentUser, targetProfile, skills, exps, certCount);
        String tier = ReadinessCalculator.getRatingTier(matchScore);
        lblScoreValue.setText(String.format("%.0f%%", matchScore));
        lblScoreValue.setForeground(tierColor(tier));
        lblTier.setText(tier);
        lblTier.setForeground(tierColor(tier));
        profileAPI.logReadinessScore(currentUser.getUserId(), targetProfile.getProfileId(), matchScore);

        // Career risk indicator
        String risk = CareerAnalyzer.riskLevel(targetProfile, skills);
        lblRisk.setText("Risk: " + risk);
        lblRisk.setBackground(riskColor(risk));

        // Progression stage
        List<CareerMilestone> roadmap = CareerProgressionEngine.buildRoadmap(targetProfile, skills, exps, certCount, matchScore);
        int pct = CareerProgressionEngine.progressPercent(roadmap);
        progressBar.setValue(pct);
        lblStage.setText("Stage: " + CareerProgressionEngine.stageLabel(pct));

        // Priority based skill gap
        txtSkillGap.setText(buildSkillGapText(skills));
        txtSkillGap.setCaretPosition(0);

        // Insights
        StringBuilder ins = new StringBuilder();
        for (String s : CareerAnalyzer.insights(currentUser, targetProfile, skills, exps, certCount)) {
            ins.append("- ").append(s).append("\n");
        }
        if (targetProfile.getMinCgpa() > 0 && currentUser.getCgpa() < targetProfile.getMinCgpa()) {
            ins.append("\nWarning: Your CGPA (").append(String.format("%.2f", currentUser.getCgpa()))
               .append(") is below the minimum recommended for ")
               .append(targetProfile.getTitle())
               .append(" (min: ").append(targetProfile.getMinCgpa()).append(").");
        }
        txtInsights.setText(ins.toString());
        txtInsights.setCaretPosition(0);
    }

    private String buildSkillGapText(List<Skill> skills) {
        List<String> critical = CareerAnalyzer.criticalGaps(targetProfile, skills);
        List<String> recommended = CareerAnalyzer.recommendedGaps(targetProfile, skills);
        StringBuilder sb = new StringBuilder("Target career: " + targetProfile.getTitle() + "\n\n");
        sb.append("CRITICAL (required skills missing):\n");
        
        if (critical.isEmpty()) 
        	sb.append("  None - all required skills present!\n");
        else for (String s : critical) 
        	sb.append("  - ").append(s).append("\n");
        sb.append("\nRECOMMENDED (nice to have):\n");
        
        if (recommended.isEmpty()) 
        	sb.append("  None outstanding.\n");
        else for (String s : recommended) 
        	sb.append("  - ").append(s).append("\n");
        sb.append("\nLearn the CRITICAL skills first, then re-calculate.");
        
        return sb.toString();
    }

    private void recommendPath() {
        var skills = skillAPI.getActiveSkillsByUser(currentUser.getUserId());
        var exps = expAPI.getActiveExperiencesByUser(currentUser.getUserId());
        int certCount = certAPI.getActiveCertificationsByUser(currentUser.getUserId()).size();

        Map<String, Double> ranked = CareerAnalyzer.matchAllCareers(currentUser, profilesList, skills, exps, certCount);
        StringBuilder sb = new StringBuilder("Your match across all career tracks:\n\n");
        String best = null;
        for (Map.Entry<String, Double> e : ranked.entrySet()) {
            if (best == null) 
            	best = e.getKey();
            String marker = "";
            if (targetProfile != null && e.getKey().equalsIgnoreCase(targetProfile.getTitle())) 
            	marker += "  <- your target";
            sb.append(String.format("  %-24s %5.1f%%%s%n", e.getKey(), e.getValue(), marker));
        }
        
        sb.append("\n");

        if (best == null) {
            sb.append("No career profiles are available to compare.");
        } else if (targetProfile == null) {
            sb.append("Best fit: ").append(best).append(". Set it as your target in Profile.");
        } else if (best.equalsIgnoreCase(targetProfile.getTitle())) {
            sb.append("Good news: ").append(targetProfile.getTitle())
              .append(" is already your best-matching career. Keep going!");
        } else {
            sb.append("You currently match ").append(best)
              .append(" better than your target (").append(targetProfile.getTitle()).append(").\n")
              .append("Consider switching your target career in Profile if it suits your goals.");
        }
        
        JOptionPane.showMessageDialog(this, sb.toString(), "Career Path Recommender", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openReport() {
        if (targetProfile == null) { 
        	promptSetTarget(); 
        	return; 
    	}
        
        openChild(new ReportForm(currentUser, targetProfile, matchScore));
    }

    private void promptSetTarget() {
        int c = JOptionPane.showConfirmDialog(this,
                "You have not selected a target career yet.\nOpen your profile to choose one now?",
                "No Target Career", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) openChild(new ProfileForm(currentUser));
    }

    private Color tierColor(String tier) {
        switch (tier) {
            case "Excellent": 
            	return UI.SUCCESS;
            case "Good":      
            	return UI.PRIMARY;
            case "Fair":      
            	return UI.ACCENT;
            default:           
            	return UI.DANGER;
        }
    }

    private Color riskColor(String risk) {
        switch (risk) {
            case "Low":    
            	return UI.SUCCESS;
            case "Medium": 
            	return UI.ACCENT;
            case "High":   
            	return UI.DANGER;
            default:        
            	return UI.MUTED;
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Log out of CareerReady?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            dispose();
        }
    }

    private String safe(String s) { 
    	return (s == null || s.isEmpty()) ? "-" : s; 
	}
}
