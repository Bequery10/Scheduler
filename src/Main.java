import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Set;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.FlowLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;

public class Main {

	static Hashtable<String, Class> table = new Hashtable<>();

	private static int limit = 100;

	private static int earlyHour = 12;

	static List<List<Boolean>> stack = new ArrayList<>(limit);
	static List<String> infoList = new ArrayList<>();

	static Hashtable<List<List<String>>, Integer> earlyTable = new Hashtable<>();

	private static List<Boolean> fillStack(List<Boolean> falseList) {

		for (int i = 0; i < 100; i++) {

			falseList.add(false);

		}

		return falseList;
	}

	private static int countEmptyDays(List<List<String>> combination) {
		// Days: 0=Monday, ..., 6=Sunday
		boolean[] hasClass = new boolean[7];
		hasClass[5] = true;
		hasClass[6] = true;
		for (List<String> section : combination) {
			for (String entry : section) {
				String lower = entry.toLowerCase();
				if (lower.contains("mo"))
					hasClass[0] = true;
				if (lower.contains("tu"))
					hasClass[1] = true;
				if (lower.contains("we"))
					hasClass[2] = true;
				if (lower.contains("th"))
					hasClass[3] = true;
				if (lower.contains("fr"))
					hasClass[4] = true;
			}
		}
		int empty = 0;
		for (boolean b : hasClass)
			if (!b)
				empty++;
		return empty;
	}

	private static void printCombinations() {
		boolean[][] occupiedHours = new boolean[7][15];
		List<List<List<String>>> combinations = new ArrayList<>();
		List<List<String>> combination = new ArrayList<>();
		List<String> nameList = new ArrayList<>();
		List<Boolean> stack = new ArrayList<>();
		fillStack(stack);
		combinations = pCHelper(stack, 0, nameList, combination, combinations, occupiedHours);

		// Use a priority queue to sort by most empty days (descending)
		PriorityQueue<ScheduleResult> PQueue = new PriorityQueue<>((a, b) -> {
			int openDayOrder = Integer.compare(b.openWeekdays, a.openWeekdays);
			if (openDayOrder != 0) {
				return openDayOrder;
			}
			return Integer.compare(a.earlyHours, b.earlyHours);
		});

		if (!combinations.isEmpty()) {
			for (List<List<String>> l : combinations) {
				int emptyDays = countEmptyDays(l);
				int early = earlyTable.get(l);
				PQueue.offer(new ScheduleResult(l, early, emptyDays));
			}
			List<ScheduleResult> results = new ArrayList<>();
			while (!PQueue.isEmpty()) {
				results.add(PQueue.poll());
			}
			Printer printer = new Printer();
			printer.print_output(results);
		} else {
			System.out.println("there is no possible combination");
		}
	}

	static int earlyHours = 0;

	private static List<List<List<String>>> pCHelper(List<Boolean> stack1, int count, List<String> nameList,
			List<List<String>> combination, List<List<List<String>>> combinations, boolean[][] occupiedHours) {

		for (String s : table.keySet()) { // ----------class
			if (nameList.contains(s))
				continue;

			boolean[][] occupiedHoursDataSaver = new boolean[7][15];//////////////////////////////////////////////////////////////

			for (int n = 0; n < occupiedHours.length; n++)
				for (int j = 0; j < occupiedHours[n].length; j++) {
					occupiedHoursDataSaver[n][j] = occupiedHours[n][j];
				}

			String name = s;

			nameList.add(s);

			Hashtable<Integer, Hashtable<String, List<Integer>>> classTable = table.get(s).sections;

			boolean passBreak = false;

			count++;

			int count1 = 0;

			int count3 = 0; // increases when a row is complete

			for (Integer i1 : classTable.keySet()) { // ---------------section
				count1++;
				int count2 = 0;

				List<String> combination1 = new ArrayList<>();
				combination1.add("\n");

				int earlyHours1 = 0;

				boolean once = true;

				List<Boolean> stack2 = new ArrayList<>(stack1.size());

				for (int i = 0; i < stack1.size(); i++) {
					stack2.add(i, stack1.get(i));
				}

				stack2.set(infoList.indexOf(name + " " + i1), true);

				for (String s1 : classTable.get(i1).keySet()) { // --------------------- day-hours

					count2++;

					List<String> combinations1 = new ArrayList<>();

					if (once) {
						combinations1.add("( sec " + (i1 + 1) + " )" + name + "\t-->\t");
						once = false;
					}

					String day = s1;
					List<Integer> hours = classTable.get(i1).get(s1);

					int column = -1;
					switch (day.toLowerCase()) {
						case "monday":
						case "mo":
							column = 0;
							break;

						case "tuesday":
						case "tu":
							column = 1;
							break;

						case "wednesday":
						case "we":
							column = 2;
							break;

						case "thursday":
						case "th":
							column = 3;
							break;

						case "friday":
						case "fr":
							column = 4;
							break;

						case "saturday":
						case "st":
							column = 5;
							break;

						case "sunday":
						case "su":
							column = 6;
							break;
					}

					boolean pass = true;

					for (int i : hours) {

						if (occupiedHours[column][i - 9] == true) {

							pass = false;

							for (int n = 0; n < occupiedHours.length; n++)
								for (int j = 0; j < occupiedHours[n].length; j++) {
									occupiedHoursDataSaver[n][j] = occupiedHours[n][j];

								}

							if (count1 == classTable.size())
								count--;

							break;
						}

						occupiedHoursDataSaver[column][i - 9] = true;

					}

					if (pass == false)
						break;

					if ((hours.get(0) - 1) <= earlyHour)
						earlyHours1++;

					if ((hours.get(0) - 1) >= 10)
						combinations1.add(day + "  " + (hours.get(0) - 1) + " - " + hours.get(hours.size() - 1));
					else
						combinations1.add(day + "  " + "0" + (hours.get(0) - 1) + " - " + hours.get(hours.size() - 1));

					combination1.add(" " + combinations1.toString());

					if (count2 == classTable.get(i1).size()) {
						combination1.add("\n");
						combination.add(combination1);
						earlyHours += earlyHours1;
					}

					List<List<String>> combinationCopy = new ArrayList<>();

					boolean allMissingsAreElective = true;
					for (String name1 : table.keySet()) {
						if (!nameList.contains(name1) && !table.get(name1).elective) {
							allMissingsAreElective = false;
						}
					}

					// System.out.println((allMissingsAreElective || count == table.size()) + "\n" +
					// combination);
					if ((allMissingsAreElective || count == table.size()) && count2 == classTable.get(i1).size()) {

						for (List<String> s2 : combination)
							combinationCopy.add(s2);

						if (stack.contains(stack2) == false) {
							List<Boolean> newStack = new ArrayList<>(stack2.size());

							for (int i = 0; i < stack2.size(); i++) {
								newStack.add(stack2.get(i));
							}

							stack.add(newStack);

							combinations.add(combinationCopy);

							earlyTable.put(combinationCopy, earlyHours);

						}

					}

					if (count2 == classTable.get(i1).size()) {

						combinations = pCHelper(stack2, count, nameList, combination, combinations,
								occupiedHoursDataSaver);

						for (int n = 0; n < occupiedHours.length; n++)
							for (int j = 0; j < occupiedHours[n].length; j++) {
								occupiedHoursDataSaver[n][j] = occupiedHours[n][j];

							}

						combination.remove(combination1);
						earlyHours -= earlyHours1;

						if (count1 == classTable.size())
							count--;

					}

				}

			}

			nameList.remove(s);
			if (passBreak)
				break;
		}
		return combinations;
	}

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		Scanner sc = new Scanner(System.in);

		System.out.println("How many classes ?");

		int n = sc.nextInt();
		sc.nextLine();

		for (int i = 0; i < n; i++) {
			System.out.println("Enter class name: ");
			String name = sc.nextLine();

			boolean elective = false;
			System.out.println("Is it elective ? (1/0)");
			String elective_string = sc.nextLine();
			elective = elective_string.toLowerCase().equals("yes") ? true : false;

			Class class1 = new Class();
			class1.name = name;
			class1.elective = elective;

			System.out.println("How many sections ?");
			int amount = sc.nextInt();
			sc.nextLine();

			String day = "";
			String hours = "";

			Hashtable<String, List<Integer>> daysAndHours = new Hashtable<>();

			for (int j = 0; j < amount; j++) {

				daysAndHours = new Hashtable<>();
				System.out.println("section: " + (j + 1));
				String info = sc.nextLine();

				if (i == n - 1 && j == amount - 1) {
					System.out.println("enter an early hour: ");
					earlyHour = sc.nextInt();
					sc.nextLine();

					sc.close();

				}

				int k = 0;

				while (k < info.length() && info.substring(k).indexOf(' ') != -1) {

					int index = info.substring(k).indexOf(' ') + k;
					// System.out.println("k: "+k+"index: "+index);

					day = info.substring(index - 2, index);

					hours = info.substring(index + 1, index + 8);

					int num1 = Integer.parseInt(hours.substring(0, 2));
					int num2 = Integer.parseInt(hours.substring(5));

					int duration = num2 - num1;

					List<Integer> list = new ArrayList<>();

					for (int l = 1; l <= duration; l++) {

						list.add(num1 + l);

					}

					daysAndHours.put(day, list);

					class1.sections.put(j, daysAndHours);

					k += 11;

				}
				infoList.add(name + " " + j);

				table.put(name, class1);
			}

		}

		printCombinations();
	}

}

class ScheduleResult {
	final List<List<String>> sections;
	final int earlyHours;
	final int openWeekdays;

	ScheduleResult(List<List<String>> sections, int earlyHours, int openWeekdays) {
		this.sections = sections;
		this.earlyHours = earlyHours;
		this.openWeekdays = openWeekdays;
	}
}

class Printer {
	private static final String[] DAYS = {
			"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
	};
	private static final Color[] COLORS = {
			new Color(147, 197, 253), new Color(134, 239, 172), new Color(252, 165, 165),
			new Color(196, 181, 253), new Color(253, 224, 71), new Color(103, 232, 249),
			new Color(253, 186, 116), new Color(249, 168, 212), new Color(165, 180, 252),
			new Color(190, 242, 100), new Color(94, 234, 212), new Color(251, 191, 36),
			new Color(248, 113, 113), new Color(129, 140, 248), new Color(74, 222, 128),
			new Color(56, 189, 248), new Color(217, 70, 239), new Color(192, 132, 252),
			new Color(45, 212, 191), new Color(163, 230, 53), new Color(251, 146, 60),
			new Color(244, 114, 182), new Color(96, 165, 250), new Color(250, 204, 21),
			new Color(52, 211, 153), new Color(167, 139, 250), new Color(239, 68, 68),
			new Color(34, 211, 238), new Color(217, 119, 6), new Color(14, 165, 233),
	};
	private final Map<String, Color> courseColors = new HashMap<>();
	private final Set<Integer> assignedColors = new HashSet<>();
	private final List<Color> shuffledColors = new ArrayList<>(Arrays.asList(COLORS));
	private final Random random = new Random();
	private int nextPaletteColor = 0;

	private static final int FIRST_HOUR = 8;
	private static final int LAST_HOUR = 23;
	private static final Pattern SECTION_PATTERN = Pattern.compile("\\(\\s*sec\\s+(\\d+)\\s*\\)(.*?)\\s*-->");
	private static final Pattern MEETING_PATTERN = Pattern.compile(
			"\\b(Monday|Mo|Tuesday|Tu|Wednesday|We|Thursday|Th|Friday|Fr|Saturday|St|Sunday|Su)\\b\\s+(\\d{1,2})\\s*-\\s*(\\d{1,2})",
			Pattern.CASE_INSENSITIVE);

	Printer() {
		Collections.shuffle(shuffledColors, random);
	}

	private Color colorForCourse(String course) {
		Color existing = courseColors.get(course);
		if (existing != null) {
			return existing;
		}

		Color color;
		if (nextPaletteColor < shuffledColors.size()) {
			color = shuffledColors.get(nextPaletteColor++);
		} else {
			do {
				color = new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256));
			} while (assignedColors.contains(color.getRGB()));
		}
		assignedColors.add(color.getRGB());
		courseColors.put(course, color);
		return color;
	}

	public void print_output(List<ScheduleResult> results) {
		SwingUtilities.invokeLater(() -> {
			JFrame frame = new JFrame("Your Weekly Schedules");
			frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			frame.setLayout(new BorderLayout(0, 12));
			frame.getContentPane().setBackground(new Color(245, 247, 250));
			frame.add(createHeader(results), BorderLayout.NORTH);

			CalendarCanvas calendar = new CalendarCanvas(this);
			JLabel summary = new JLabel();
			summary.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
			summary.setForeground(new Color(55, 65, 81));
			summary.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));

			int[] selected = { 0 };
			boolean[] updatingSlider = { false };
			JButton previous = new JButton("< Previous");
			JButton next = new JButton("Next >");
			JSlider scheduleSlider = new JSlider(1, results.size(), 1);
			scheduleSlider.setPreferredSize(new Dimension(180, 32));
			scheduleSlider.setPaintTicks(true);
			scheduleSlider.setMajorTickSpacing(Math.max(1, (results.size() - 1) / 4));
			JLabel counter = new JLabel();
			counter.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
			counter.setForeground(Color.BLACK);
			JPanel navigation = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
			navigation.setOpaque(false);
			navigation.add(previous);
			navigation.add(scheduleSlider);
			navigation.add(counter);
			navigation.add(next);

			Runnable updateSchedule = () -> {
				ScheduleResult result = results.get(selected[0]);
				updatingSlider[0] = true;
				scheduleSlider.setValue(selected[0] + 1);
				updatingSlider[0] = false;
				counter.setText("Schedule " + (selected[0] + 1) + " of " + results.size());
				summary.setText("  " + result.sections.size() + " classes"
						+ "     |     " + result.earlyHours + " early starts"
						+ "     |     " + result.openWeekdays + " free weekdays");
				calendar.setSchedule(result);
				previous.setEnabled(selected[0] > 0);
				next.setEnabled(selected[0] < results.size() - 1);
			};
			scheduleSlider.addChangeListener(event -> {
				if (!updatingSlider[0]) {
					selected[0] = scheduleSlider.getValue() - 1;
					updateSchedule.run();
				}
			});
			previous.addActionListener(event -> {
				selected[0]--;
				updateSchedule.run();
			});
			next.addActionListener(event -> {
				selected[0]++;
				updateSchedule.run();
			});

			JPanel content = new JPanel(new BorderLayout(0, 12));
			content.setOpaque(false);
			content.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
			JPanel details = new JPanel(new BorderLayout());
			details.setOpaque(false);
			details.add(summary, BorderLayout.WEST);
			details.add(navigation, BorderLayout.EAST);
			content.add(details, BorderLayout.NORTH);
			content.add(new JScrollPane(calendar), BorderLayout.CENTER);
			frame.add(content, BorderLayout.CENTER);
			frame.setSize(1160, 850);
			frame.setLocationByPlatform(true);
			updateSchedule.run();
			frame.setVisible(true);
		});
	}

	private JPanel createHeader(List<ScheduleResult> results) {
		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(new Color(31, 55, 86));
		header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
		JLabel title = new JLabel("WEEKLY SCHEDULE");
		title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
		title.setForeground(Color.WHITE);
		JLabel subtitle = new JLabel(results.size() + " possible combinations");
		subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
		subtitle.setForeground(new Color(203, 213, 225));
		JPanel labels = new JPanel(new BorderLayout(0, 3));
		labels.setOpaque(false);
		labels.add(title, BorderLayout.NORTH);
		labels.add(subtitle, BorderLayout.SOUTH);
		header.add(labels, BorderLayout.WEST);
		return header;
	}

	private static class Meeting {
		final String course;
		final int section;
		final int day;
		final int start;
		final int end;
		final Color color;

		Meeting(String course, int section, int day, int start, int end, Color color) {
			this.course = course;
			this.section = section;
			this.day = day;
			this.start = start;
			this.end = end;
			this.color = color;
		}
	}

	private static class CalendarCanvas extends JPanel {
		private static final int TIME_WIDTH = 66;
		private static final int DAY_WIDTH = 148;
		private static final int HEADER_HEIGHT = 42;
		private static final int ROW_HEIGHT = 48;
		private final Printer printer;
		private List<Meeting> meetings = new ArrayList<>();

		CalendarCanvas(Printer printer) {
			this.printer = printer;
			setBackground(Color.WHITE);
			setPreferredSize(new Dimension(TIME_WIDTH + DAYS.length * DAY_WIDTH,
					HEADER_HEIGHT + (LAST_HOUR - FIRST_HOUR) * ROW_HEIGHT));
		}

		void setSchedule(ScheduleResult schedule) {
			meetings = new ArrayList<>();
			for (List<String> section : schedule.sections) {
				String details = String.join(" ", section);
				Matcher sectionMatcher = SECTION_PATTERN.matcher(details);
				if (!sectionMatcher.find()) {
					continue;
				}
				int sectionNumber = Integer.parseInt(sectionMatcher.group(1));
				String course = sectionMatcher.group(2).trim();
				Matcher meetingMatcher = MEETING_PATTERN.matcher(details);
				while (meetingMatcher.find()) {
					int start = Integer.parseInt(meetingMatcher.group(2));
					int end = Integer.parseInt(meetingMatcher.group(3));
					int day = dayIndex(meetingMatcher.group(1));
					if (day >= 0 && start >= FIRST_HOUR && end <= LAST_HOUR && start < end) {
						meetings.add(new Meeting(course, sectionNumber, day, start, end,
								printer.colorForCourse(course)));
					}
				}
			}
			repaint();
		}

		private int dayIndex(String day) {
			switch (day.toLowerCase()) {
				case "monday":
				case "mo":
					return 0;
				case "tuesday":
				case "tu":
					return 1;
				case "wednesday":
				case "we":
					return 2;
				case "thursday":
				case "th":
					return 3;
				case "friday":
				case "fr":
					return 4;
				case "saturday":
				case "st":
					return 5;
				case "sunday":
				case "su":
					return 6;
				default:
					return -1;
			}
		}

		@Override
		protected void paintComponent(Graphics graphics) {
			super.paintComponent(graphics);
			Graphics2D g = (Graphics2D) graphics.create();
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			g.setColor(new Color(31, 55, 86));
			g.fillRect(0, 0, getWidth(), HEADER_HEIGHT);
			g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
			g.setColor(Color.WHITE);
			for (int day = 0; day < DAYS.length; day++) {
				int x = TIME_WIDTH + day * DAY_WIDTH;
				g.drawString(DAYS[day], x + 12, 27);
			}

			for (int hour = FIRST_HOUR; hour < LAST_HOUR; hour++) {
				int y = HEADER_HEIGHT + (hour - FIRST_HOUR) * ROW_HEIGHT;
				g.setColor(new Color(249, 250, 251));
				g.fillRect(0, y, TIME_WIDTH, ROW_HEIGHT);
				g.setColor(new Color(107, 114, 128));
				g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
				g.drawString(String.format("%02d:00", hour), 10, y + 18);

				for (int day = 0; day < DAYS.length; day++) {
					int x = TIME_WIDTH + day * DAY_WIDTH;
					g.setColor(Color.WHITE);
					g.fillRect(x, y, DAY_WIDTH, ROW_HEIGHT);
					g.setColor(new Color(229, 231, 235));
					g.drawRect(x, y, DAY_WIDTH, ROW_HEIGHT);
				}
			}

			for (Meeting meeting : meetings) {
				int x = TIME_WIDTH + meeting.day * DAY_WIDTH + 5;
				int y = HEADER_HEIGHT + (meeting.start - FIRST_HOUR) * ROW_HEIGHT + 3;
				int height = (meeting.end - meeting.start) * ROW_HEIGHT - 6;
				g.setColor(meeting.color);
				g.fillRoundRect(x, y, DAY_WIDTH - 10, height, 12, 12);
				g.setColor(meeting.color.darker());
				g.drawRoundRect(x, y, DAY_WIDTH - 10, height, 12, 12);
				g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
				g.drawString(meeting.course, x + 8, y + 17);
				g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
				g.drawString("Section " + meeting.section + "  |  "
						+ String.format("%02d:00-%02d:00", meeting.start, meeting.end),
						x + 8, y + 33);
			}
			g.dispose();
		}
	}
}

class Class {
	String name = "";
	boolean elective = false;
	Hashtable<Integer, Hashtable<String, List<Integer>>> sections = new Hashtable<>();

}
