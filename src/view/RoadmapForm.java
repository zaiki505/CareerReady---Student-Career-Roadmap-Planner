package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.List;
import model.User;
import model.CareerProfile;
import model.CareerMilestone;
import model.Skill;
import api.SkillAPI;
import api.ExperienceAPI;
import api.CertificationAPI;
import util.CareerProgressionEngine;
import util.ReadinessCalculator;

public class RoadmapForm extends JFrame {
    public RoadmapForm(User user, CareerProfile target) {
        setTitle("Career Roadmap - " + (target != null ? target.getTitle() : ""));
        setSize(640, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UI.BG);

        var skills = new SkillAPI().getActiveSkillsByUser(user.getUserId());
        var exps = new ExperienceAPI().getActiveExperiencesByUser(user.getUserId());
        int certCount = new CertificationAPI().getActiveCertificationsByUser(user.getUserId()).size();
        double match = (target != null) ? ReadinessCalculator.calculateScore(user, target, skills, exps, certCount) : 0.0;

        List<CareerMilestone> roadmap = CareerProgressionEngine.buildRoadmap(target, skills, exps, certCount, match);
        int pct = CareerProgressionEngine.progressPercent(roadmap);

        add(UI.headerBar("Career Roadmap", (target != null ? target.getTitle() : "") + "  -  " + CareerProgressionEngine.stageLabel(pct)), BorderLayout.NORTH);

        // Progress bar
        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(14, 18, 4, 18));
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(pct);
        bar.setStringPainted(true);
        bar.setForeground(UI.PRIMARY);
        bar.setPreferredSize(new Dimension(0, 26));
        top.add(UI.label("Overall progression: " + pct + "%", UI.BODY_BOLD, UI.TEXT), BorderLayout.NORTH);
        top.add(bar, BorderLayout.CENTER);

        // Milestone list
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(new EmptyBorder(6, 18, 12, 18));

        if (target == null) {
            list.add(UI.label("Set a target career in your profile to generate your roadmap.", UI.BODY, UI.MUTED));
        } else {
            int i = 1;
            for (CareerMilestone m : roadmap) 
            	list.add(milestoneRow(i++, m));
            list.add(Box.createVerticalStrut(10));
            list.add(badgesPanel(roadmap));
        }

        JScrollPane sp = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(top, BorderLayout.NORTH);
        centerWrap.add(sp, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        JButton btnClose = UI.ghost("Close");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actions.setOpaque(false);
        actions.add(btnClose);
        add(actions, BorderLayout.SOUTH);
        btnClose.addActionListener(e -> dispose());
    }

    private JPanel milestoneRow(int index, CareerMilestone m) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(UI.CARD);
        row.setBorder(BorderFactory.createCompoundBorder(new LineBorder(UI.BORDER, 1, true), new EmptyBorder(10, 12, 10, 12)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel chip = new JLabel(statusIcon(m), SwingConstants.CENTER);
        chip.setOpaque(true);
        chip.setForeground(Color.WHITE);
        chip.setBackground(statusColor(m));
        chip.setFont(new Font("Segoe UI", Font.BOLD, 16));
        chip.setPreferredSize(new Dimension(34, 34));
        chip.setBorder(new LineBorder(statusColor(m).darker(), 1, true));
        JPanel chipWrap = new JPanel(new GridBagLayout());
        chipWrap.setOpaque(false);
        chipWrap.add(chip);
        row.add(chipWrap, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = UI.label("Milestone " + index + ": " + m.getName(), UI.BODY_BOLD, UI.TEXT);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel req = UI.label("Requires: " + m.getRequirement(), UI.SMALL, UI.MUTED);
        req.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(name);
        text.add(req);
        row.add(text, BorderLayout.CENTER);

        JLabel status = UI.label(m.getStatus(), UI.BODY_BOLD, statusColor(m));
        row.add(status, BorderLayout.EAST);

        JPanel spacer = new JPanel(new BorderLayout());
        spacer.setOpaque(false);
        spacer.add(row, BorderLayout.CENTER);
        spacer.setBorder(new EmptyBorder(0, 0, 8, 0));
        spacer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        return spacer;
    }

    private JPanel badgesPanel(List<CareerMilestone> roadmap) {
        JPanel card = UI.card("Achievement Badges");
        JPanel flow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        flow.setOpaque(false);
        boolean any = false;
        for (CareerMilestone m : roadmap) {
            if (m.isUnlocked()) {
                any = true;
                JLabel badge = new JLabel("★ " + m.getBadge());
                badge.setOpaque(true);
                badge.setBackground(new Color(0xFFF3E0));
                badge.setForeground(new Color(0xE65100));
                badge.setFont(UI.BODY_BOLD);
                badge.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(0xFFB74D), 1, true), new EmptyBorder(5, 10, 5, 10)));
                flow.add(badge);
            }
        }
        if (!any) 
        	flow.add(UI.label("No badges yet - unlock milestones to earn them.", UI.BODY, UI.MUTED));
        card.add(flow, BorderLayout.CENTER);
        return card;
    }

    private String statusIcon(CareerMilestone m) {
        if (m.isUnlocked())    return "✓";
        if (m.isInProgress())  return "~";
        return "✗";
    }

    private Color statusColor(CareerMilestone m) {
        if (m.isUnlocked()) 
        	return UI.SUCCESS;
        if (m.isInProgress()) 
        	return UI.ACCENT;
        return UI.MUTED;
    }
}
