package util;

import model.Skill;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.util.List;
import java.util.Map;

public class ChartGenerator {

    public static ChartPanel createReadinessBreakdownChart(double skills, double experience, double certs, double cgpa) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(skills,     "Points", "Skills (40)");
        dataset.addValue(experience, "Points", "Experience (25)");
        dataset.addValue(certs,      "Points", "Certifications (20)");
        dataset.addValue(cgpa,       "Points", "CGPA (15)");

        JFreeChart barChart = ChartFactory.createBarChart("Readiness Score Composition", "Component", "Points Contributed", dataset, PlotOrientation.VERTICAL, false, true, false);
        return new ChartPanel(barChart);
    }

    public static ChartPanel createReadinessTrendChart(Map<String, Double> history) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (history == null || history.isEmpty()) {
            dataset.addValue(0, "Readiness", "No data yet");
        } else {
            for (Map.Entry<String, Double> e : history.entrySet()) {
                dataset.addValue(e.getValue(), "Readiness", e.getKey());
            }
        }
        JFreeChart lineChart = ChartFactory.createLineChart("Career Readiness Trend", "Calculation", "Score (%)", dataset, PlotOrientation.VERTICAL, false, true, false);
        return new ChartPanel(lineChart);
    }

    public static ChartPanel createSkillDistributionChart(List<Skill> skills) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        if (skills == null || skills.isEmpty()) {
            dataset.addValue(0, "Proficiency", "No skills");
        } else {
            for (Skill s : skills) {
                dataset.addValue(s.getProficiencyLevel(), "Proficiency", s.getSkillName());
            }
        }
        JFreeChart barChart = ChartFactory.createBarChart("Skill Proficiency Distribution", "Skill", "Level (1-5)", dataset, PlotOrientation.VERTICAL, false, true, false);
        return new ChartPanel(barChart);
    }

    public static ChartPanel createMilestoneCompletionChart(int completed, int remaining) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        if (completed == 0 && remaining == 0) {
            dataset.setValue("No milestones", 1);
        } else {
            dataset.setValue("Completed", completed);
            dataset.setValue("Remaining", remaining);
        }
        JFreeChart pieChart = ChartFactory.createPieChart("Milestone Completion", dataset, true, true, false);
        return new ChartPanel(pieChart);
    }
}
