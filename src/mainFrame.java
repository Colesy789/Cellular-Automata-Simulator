import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.BoxLayout;
import java.awt.FlowLayout;
import java.awt.BorderLayout;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

import javax.swing.JLabel;
import java.awt.GridLayout;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;

import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.awt.event.ActionEvent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.JCheckBox;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import java.awt.CardLayout;
import javax.swing.SpringLayout;

public class mainFrame extends JFrame implements ActionListener {

	private JPanel p_Master;
	private JTextField vt_height;
	private JTextField vt_width;
	private JTable table_Neigh;
	
	private CardLayout cl;
	private JPanel p_customSettings;
	
	private JTable simulationTable;
	private JPanel p_Sim;
	private JPanel p_simControl;
	private JLabel vt_tickTime;
	private JLabel vt_CurrentTick;
	
	private String[][] simGrid;
	private String[][] savedSimGrid;
	private int[][] relativeNeighbourhood;
	private String[][] sortedRules;
	
	private int width;
	private int height;
	private JLabel vt_simDetails;
	
	private String tickTime = "1";
	
	private String edgeType = "Endless";
	private String neighbourhoodType;
	private String[][] neighbourhood = new String[][] {
		{"","","","","","","","","","",""},
		{"","","","","","","","","","",""},
		{"","","","","","","","","","",""},
		{"","","","","","","","","","",""},
		{"","","","","1","1","1","","","",""},
		{"","","","","1","O","1","","","",""},
		{"","","","","1","1","1","","","",""},
		{"","","","","","","","","","",""},
		{"","","","","","","","","","",""},
		{"","","","","","","","","","",""},
		{"","","","","","","","","","",""}};
	private String[][] rules = new String[][] {
		{"1", "1", "<", "2", "0"},
		{"1", "1", ">", "1", "1"},
		{"1", "1", "<", "3", "1"},
		{"1", "1", ">", "3", "0"},
		{"0", "1", "=", "3", "1"}};
		
	private int numStates = 2;
	
	public Boolean isRunning = true;
	private Boolean newSaveGrid = true;
	
	private int selectedRule;
	private JLabel vt_currentState;
	private JComboBox cb_currentRule;
	private JComboBox cb_mainRule;
	private JComboBox cb_secondRule;
	private JComboBox cb_interactionType;
	private JTextField tf_comparisonNumber;
	private JComboBox cb_resultantState;
	private String[] currentRuleCreate;
	
	private int selectedState;
	private JComboBox cb_State;
	private JTextField tf_stateName;
	private JTextField tf_stateColour;
	private JPanel colourDemo;
	private String[] stateNames = {"Dead", "Alive"};
	private String[] stateColours = {"#FFFFFF","#000000"};
	private Color[] calcStateColours;
	private JLabel vt_currentlySelectedState;
	
	public Timer timer;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					mainFrame frame = new mainFrame();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public mainFrame() {
		setTitle("Custom Cellular Automaton Simulator");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1165, 843);
		p_Master = new JPanel();

		setContentPane(p_Master);
		p_Master.setLayout(new BorderLayout(0, 0));
		
		JPanel p_Settings = new JPanel();
		p_Master.add(p_Settings, BorderLayout.WEST);
		p_Settings.setLayout(new BorderLayout(0, 0));
		
		JPanel p_simSettings = new JPanel();
		p_simSettings.setBorder(new MatteBorder(1, 1, 0, 1, (Color) new Color(0, 0, 0)));
		p_Settings.add(p_simSettings, BorderLayout.NORTH);
		p_simSettings.setLayout(new GridLayout(0, 1, 5, 5));
		
		JPanel p_simPreset = new JPanel();
		p_simSettings.add(p_simPreset);
		p_simPreset.setLayout(new BorderLayout(0, 5));
		
		JLabel ST_Preset = new JLabel("Automaton Preset:  ");
		p_simPreset.add(ST_Preset, BorderLayout.WEST);
		
		String preSets[] = {"Original (Moore)","Original (Von Neumann)"};
		JComboBox cb_simPresets = new JComboBox(preSets);
		p_simPreset.add(cb_simPresets, BorderLayout.CENTER);
		
		JButton btn_loadPreset = new JButton("Load Preset");
		p_simSettings.add(btn_loadPreset);
		btn_loadPreset.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String selectedPreset = cb_simPresets.getSelectedItem().toString();
				newSaveGrid = true;
				stateNames = new String[]{"Dead", "Alive"};
				numStates = 2;
				stateColours = new String[]{"#FFFFFF","#000000"};
				
				try {
					p_Sim.remove(simulationTable);
				} catch(Exception error){
					System.out.println("Element not found.");
				}
				
				if (selectedPreset == "Original (Moore)") {
					width = 25;
					height = 25;
					vt_simDetails.setText("Moore Neighbourhood, R = 1 |Dead = 0 (Hidden) ,  Live = 1 | E = Error with your rule set");
					neighbourhood = new String[][] {
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","1","1","1","","","",""},
						{"","","","","1","O","1","","","",""},
						{"","","","","1","1","1","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""}};
					rules = new String[][] {
						{"1", "1", "<", "2", "0"},
						{"1", "1", ">", "1", "1"},
						{"1", "1", "<", "3", "1"},
						{"1", "1", ">", "3", "0"},
						{"0", "1", "=", "3", "1"}};
					
				} else if (selectedPreset == "Original (Von Neumann)") {
					width = 25;
					height = 25;
					vt_simDetails.setText("Von Neumann Neighbourhood, R = 1 |Dead = 0 (Hidden) ,  Live = 1 | E = Error with your rule set");
					neighbourhood = new String[][] {
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","1","","","","",""},
						{"","","","","1","O","1","","","",""},
						{"","","","","","1","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""},
						{"","","","","","","","","","",""}};
					rules = new String[][] {
						{"1", "1", "<", "2", "0"},
						{"1", "1", ">", "1", "1"},
						{"1", "1", "<", "3", "1"},
						{"1", "1", ">", "3", "0"},
						{"0", "1", "=", "3", "1"}};
				} else {
					
				}
				
				simulationTable = new JTable(width,height) {
					@Override
			        public Component prepareRenderer(TableCellRenderer renderer, int row,
			                int column) {
			            JComponent component = (JComponent) super.prepareRenderer(renderer, row, column);  

			            if(String.valueOf(getValueAt(row, column)).contains("1")) {
			                component.setBackground(Color.BLACK);
			            } else if(String.valueOf(getValueAt(row, column)).contains("0")){
			                component.setBackground(Color.WHITE);
			            }

			            return component;
			        }
				};
				p_Sim.add(simulationTable);
				
				simulationTable.addComponentListener(new ComponentAdapter(){

				    @Override
				    public void componentResized(ComponentEvent e){
				        //Get new JTable component size
				    	int rowCount = simulationTable.getRowCount();
				    	int colCount = simulationTable.getColumnCount();
				    	
				        Dimension size = getSize();
				        
				        int cellSize;

				        //Check if height or width is the limiting factor and set cell size accordingly
				        if (size.height / rowCount > size.width / colCount){
				            cellSize = size.width / colCount;
				        }
				        else{
				            cellSize = size.height / rowCount;
				        }
				        
				        cellSize = cellSize - 4;
				        
				        //Set new row height to our new size
				        simulationTable.setRowHeight(cellSize);
				        
				        //Set new column width to our new size
				        for (int i = 0; i < colCount; i++){
				        	simulationTable.getColumnModel().getColumn(i).setMaxWidth(cellSize);
				        }
				    }
				});
				
				p_Sim.validate();
			}
		});
		
		JSeparator separator = new JSeparator();
		p_simSettings.add(separator);
		
		JLabel ST_Custom = new JLabel("Custom Setup:");
		p_simSettings.add(ST_Custom);
		ST_Custom.setHorizontalAlignment(SwingConstants.CENTER);
		
		JPanel p_girdX = new JPanel();
		p_simSettings.add(p_girdX);
		p_girdX.setLayout(new GridLayout(0, 2, 0, 5));
		
		JLabel ST_gridX = new JLabel(" Grid X (Width):");
		p_girdX.add(ST_gridX);
		
		vt_width = new JTextField();
		vt_width.setText("5");
		p_girdX.add(vt_width);
		vt_width.setColumns(10);
		
		JPanel p_gridY = new JPanel();
		p_simSettings.add(p_gridY);
		p_gridY.setLayout(new GridLayout(0, 2, 0, 0));
		
		JLabel ST_gridY = new JLabel(" Grid Y (Height):");
		p_gridY.add(ST_gridY);
		
		vt_height = new JTextField();
		vt_height.setText("5");
		p_gridY.add(vt_height);
		vt_height.setColumns(10);
		
		JPanel p_edgeType = new JPanel();
		p_simSettings.add(p_edgeType);
		p_edgeType.setLayout(new GridLayout(0, 2, 0, 0));
		
		JLabel lblNewLabel = new JLabel(" Grid Edge Type:");
		lblNewLabel.setHorizontalAlignment(SwingConstants.LEFT);
		p_edgeType.add(lblNewLabel);
		
		String EdgeTypes[] = {"Endless", "Looping", "Dead"};
		JComboBox cb_edgeType = new JComboBox(EdgeTypes);
		p_edgeType.add(cb_edgeType);
		
		JPanel p_neighType = new JPanel();
		p_simSettings.add(p_neighType);
		p_neighType.setLayout(new GridLayout(1, 0, 0, 0));
		
		JLabel ST_Neighbourhood = new JLabel(" Neighbourhood Type:");
		p_neighType.add(ST_Neighbourhood);
		
		String neighTypes[] = {"Moore", "Von Neumann"};
		JComboBox cb_neighType = new JComboBox(neighTypes);
		p_neighType.add(cb_neighType);
		
		JPanel p_radialVal = new JPanel();
		p_simSettings.add(p_radialVal);
		p_radialVal.setLayout(new GridLayout(1, 2, 0, 0));
		
		JLabel ST_RValue = new JLabel(" Radial Value:");
		p_radialVal.add(ST_RValue);
		
		String radialValues[] = {"1", "2", "3", "4", "5"};
		JComboBox cb_radialValue = new JComboBox(radialValues);
		p_radialVal.add(cb_radialValue);
		
		JPanel p_createNeigh = new JPanel();
		p_simSettings.add(p_createNeigh);
		p_createNeigh.setLayout(new GridLayout(0, 3, 0, 0));
		
		JButton btn_createNeigh = new JButton("Create"); /////////////////////////
		btn_createNeigh.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				cl.show(p_customSettings, "NEIGHBOURHOOD");
			}
		});
		
		JLabel ST_CustomNeighbourhood = new JLabel(" Custom Neighbourhood:");
		p_createNeigh.add(ST_CustomNeighbourhood);
		
		JCheckBox tb_customNeigh = new JCheckBox("Use Custom");
		tb_customNeigh.setHorizontalAlignment(SwingConstants.CENTER);
		p_createNeigh.add(tb_customNeigh);
		p_createNeigh.add(btn_createNeigh);
		
		JPanel p_customS = new JPanel();
		p_simSettings.add(p_customS);
		p_customS.setLayout(new GridLayout(0, 3, 0, 0));
		
		JButton btn_createState = new JButton("Create");
		btn_createState.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				updateCreateStates (cb_State, tf_stateName, tf_stateColour, colourDemo, stateNames, stateColours, numStates, vt_currentlySelectedState, 
						selectedState);
				
				cl.show(p_customSettings, "STATES");
			}
		});
		
		JLabel ST_CustomStates = new JLabel(" Custom States:");
		p_customS.add(ST_CustomStates);
		
		JCheckBox tb_customState = new JCheckBox("Use Custom");
		p_customS.add(tb_customState);
		tb_customState.setHorizontalAlignment(SwingConstants.CENTER);
		p_customS.add(btn_createState);
		
		JPanel p_customR = new JPanel();
		p_simSettings.add(p_customR);
		p_customR.setLayout(new GridLayout(0, 3, 0, 0));
		
		JLabel ST_CustomRule = new JLabel(" Custom Rules:");
		p_customR.add(ST_CustomRule);
		
		JButton btn_createRule = new JButton("Create");
		btn_createRule.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				currentRuleCreate = new String[rules.length];
				selectedRule = 0;
				
				for (int i = 0; i < rules.length; i++){
					currentRuleCreate[i] = Arrays.toString(rules[i]);
				}
				

				cb_currentRule.removeAllItems();
				for (int i = 0; i < currentRuleCreate.length; i++){
					if (cb_currentRule.getItemCount() < rules.length) {
						cb_currentRule.addItem(currentRuleCreate[i]);
					}
				}
				
				cl.show(p_customSettings, "RULES");
			}
		});
		
		JCheckBox tb_customRule = new JCheckBox("Use Custom");
		tb_customRule.setHorizontalAlignment(SwingConstants.CENTER);
		p_customR.add(tb_customRule);
		p_customR.add(btn_createRule);
		
		JButton btn_loadCustom = new JButton("Load Custom Cellular Automaton");
		btn_loadCustom.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				String selectedNeighbourhood = cb_neighType.getSelectedItem().toString();
				
				newSaveGrid = true;
				
				numStates = stateNames.length;
				calcStateColours = calculateStateColours (stateColours, numStates);
				
				edgeType = String.valueOf(cb_edgeType.getSelectedItem());
				
				try {
					p_Sim.remove(simulationTable);
				} catch(Exception error){
					System.out.print("Element not found.");
				}
				
				width = Integer.valueOf(vt_width.getText());
				height = Integer.valueOf(vt_height.getText());
				
				int radialValue = Integer.valueOf(cb_radialValue.getSelectedItem().toString());
				
				Boolean customNeigh = tb_customNeigh.isSelected();
				Boolean customStates = tb_customState.isSelected();
				Boolean customRules = tb_customRule.isSelected();
				
				if (!customStates) {
					numStates = 2;
					stateNames = new String[]{"Dead","Alive"};
					stateColours = new String[]{"#FFFFFF","#000000"};
				}
				
				if (!customRules) {
					rules = new String[][] {
						{"1", "1", "<", "2", "0"},
						{"1", "1", ">", "1", "1"},
						{"1", "1", "<", "3", "1"},
						{"1", "1", ">", "3", "0"},
						{"0", "1", "=", "3", "1"}};
				}
				
				if (!customNeigh) {
					if (selectedNeighbourhood == "Moore"){
						
						if (radialValue == 1) {
							neighbourhood = new String[][] {
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","1","1","1","","","",""},
								{"","","","","1","O","1","","","",""},
								{"","","","","1","1","1","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""}};
							vt_simDetails.setText("Moore Neighbourhood, R = 1 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						} else if (radialValue == 2) {
							neighbourhood = new String[][] {
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","1","1","1","1","1","","",""},
								{"","","","1","","","","1","","",""},
								{"","","","1","","O","","1","","",""},
								{"","","","1","","","","1","","",""},
								{"","","","1","1","1","1","1","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""}};
							vt_simDetails.setText("Moore Neighbourhood, R = 2 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						} else if (radialValue == 3) {
							neighbourhood = new String[][] {
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","1","1","1","1","1","1","1","",""},
								{"","","1","","","","","","1","",""},
								{"","","1","","","","","","1","",""},
								{"","","1","","","O","","","1","",""},
								{"","","1","","","","","","1","",""},
								{"","","1","","","","","","1","",""},
								{"","","1","1","1","1","1","1","1","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""}};
							vt_simDetails.setText("Moore Neighbourhood, R = 3 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						} else if (radialValue == 4) {
							neighbourhood = new String[][] {
								{"","","","","","","","","","",""},
								{"","1","1","1","1","1","1","1","1","1",""},
								{"","1","","","","","","","","1",""},
								{"","1","","","","","","","","1",""},
								{"","1","","","","","","","","1",""},
								{"","1","","","","O","","","","1",""},
								{"","1","","","","","","","","1",""},
								{"","1","","","","","","","","1",""},
								{"","1","","","","","","","","1",""},
								{"","1","1","1","1","1","1","1","1","1",""},
								{"","","","","","","","","","",""}};
							vt_simDetails.setText("Moore Neighbourhood, R = 4 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						} else if (radialValue == 5) {
							neighbourhood = new String[][] {
								{"1","1","1","1","1","1","1","1","1","1","1"},
								{"1","","","","","","","","","","1"},
								{"1","","","","","","","","","","1"},
								{"1","","","","","","","","","","1"},
								{"1","","","","","","","","","","1"},
								{"1","","","","","O","","","","","1"},
								{"1","","","","","","","","","","1"},
								{"1","","","","","","","","","","1"},
								{"1","","","","","","","","","","1"},
								{"1","","","","","","","","","","1"},
								{"1","1","1","1","1","1","1","1","1","1","1"}};
							vt_simDetails.setText("Moore Neighbourhood, R = 5 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						}
						
					}else if (selectedNeighbourhood == "Von Neumann"){
						
						if (radialValue == 1) {
							neighbourhood = new String[][] {
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","1","","","","",""},
								{"","","","","1","O","1","","","",""},
								{"","","","","","1","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""}};
							vt_simDetails.setText("Von Neumann Neighbourhood, R = 1 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						} else if (radialValue == 2) {
							neighbourhood = new String[][] {
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","1","","","","",""},
								{"","","","","1","","1","","","",""},
								{"","","","1","","O","","1","","",""},
								{"","","","","1","","1","","","",""},
								{"","","","","","1","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""}};
							vt_simDetails.setText("Von Neumann Neighbourhood, R = 2 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						} else if (radialValue == 3) {
							neighbourhood = new String[][] {
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","1","","","","",""},
								{"","","","","1","","1","","","",""},
								{"","","","1","","","","1","","",""},
								{"","","1","","","O","","","1","",""},
								{"","","","1","","","","1","","",""},
								{"","","","","1","","1","","","",""},
								{"","","","","","1","","","","",""},
								{"","","","","","","","","","",""},
								{"","","","","","","","","","",""}};
							vt_simDetails.setText("Von Neumann Neighbourhood, R = 3 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						} else if (radialValue == 4) {
							neighbourhood = new String[][] {
								{"","","","","","","","","","",""},
								{"","","","","","1","","","","",""},
								{"","","","","1","","1","","","",""},
								{"","","","1","","","","1","","",""},
								{"","","1","","","","","","1","",""},
								{"","1","","","","O","","","","1",""},
								{"","","1","","","","","","1","",""},
								{"","","","1","","","","1","","",""},
								{"","","","","1","","1","","","",""},
								{"","","","","","1","","","","",""},
								{"","","","","","","","","","",""}};
							vt_simDetails.setText("Von Neumann Neighbourhood, R = 4 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						} else if (radialValue == 5) {
							neighbourhood = new String[][] {
								{"","","","","","1","","","","",""},
								{"","","","","1","","1","","","",""},
								{"","","","1","","","","1","","",""},
								{"","","1","","","","","","1","",""},
								{"","1","","","","","","","","1",""},
								{"1","","","","","O","","","","","1"},
								{"","1","","","","","","","","1",""},
								{"","","1","","","","","","1","",""},
								{"","","","1","","","","1","","",""},
								{"","","","","1","","1","","","",""},
								{"","","","","","1","","","","",""}};
							vt_simDetails.setText("Von Neumann Neighbourhood, R = 5 | Live = 1 , Dead = 0 (Hidden) | E = Error with your rule set");
						} 
					}
				} else {
					
					String simDetails = "Custom Neighbourhood | ";
					
					for (int i = 0; i < stateNames.length; i++){
						
						simDetails = simDetails + stateNames[i] + " = " + String.valueOf(i) + " , ";
						
					}
					
					simDetails = simDetails + "E = Error with your rule set";
					vt_simDetails.setText(simDetails);
				}
				
				simulationTable = new JTable(width,height) {
					@Override
			        public Component prepareRenderer(TableCellRenderer renderer, int row,
			                int column) {
			            JComponent component = (JComponent) super.prepareRenderer(renderer, row, column);  

			            for (int i = 0; i < calcStateColours.length; i++){
				            if(String.valueOf(getValueAt(row, column)).contains(String.valueOf(i))) {
				                component.setBackground(calcStateColours[i]);
				            }
			            }

			            return component;
			        }
				};
				p_Sim.add(simulationTable);
				
				simulationTable.addComponentListener(new ComponentAdapter(){

				    @Override
				    public void componentResized(ComponentEvent e){
				        //Get new JTable component size
				    	int rowCount = simulationTable.getRowCount();
				    	int colCount = simulationTable.getColumnCount();
				    	
				        Dimension size = getSize();
				        
				        int cellSize;

				        //Check if height or width is the limiting factor and set cell size accordingly
				        if (size.height / rowCount > size.width / colCount){
				            cellSize = size.width / colCount;
				        }
				        else{
				            cellSize = size.height / rowCount;
				        }
				        
				        cellSize = cellSize - 4;
				        
				        //Set new row height to our new size
				        simulationTable.setRowHeight(cellSize);
				        
				        //Set new column width to our new size
				        for (int i = 0; i < colCount; i++){
				        	simulationTable.getColumnModel().getColumn(i).setMaxWidth(cellSize);
				        }
				    }
				});
				
				p_Sim.validate();
				updateCreateStates (cb_State, tf_stateName, tf_stateColour, colourDemo, stateNames,
						stateColours, numStates, vt_currentlySelectedState, selectedState);
				
				updateCreateRules (currentRuleCreate, selectedRule, rules, cb_currentRule, cb_mainRule, 
						cb_secondRule, cb_interactionType, tf_comparisonNumber, cb_resultantState, numStates, vt_currentState);
			}
		});
		p_simSettings.add(btn_loadCustom);
		
		p_customSettings = new JPanel(new CardLayout()); ////////////////////////////////////////////////////////////////////////////////////
		p_customSettings.setBorder(new MatteBorder(1, 1, 1, 1, (Color) new Color(0, 0, 0)));
		p_Settings.add(p_customSettings, BorderLayout.CENTER);
		
		JPanel p_customNeigh = new JPanel();
		p_customSettings.add(p_customNeigh, "NEIGHBOURHOOD");
		p_customNeigh.setLayout(new BorderLayout(0, 0));
		
		JPanel p_titleHolder = new JPanel();
		p_customNeigh.add(p_titleHolder, BorderLayout.NORTH);
		p_titleHolder.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
		
		JLabel ST_customNeigh = new JLabel("Create Custom Neighbourhood:");
		ST_customNeigh.setHorizontalAlignment(SwingConstants.CENTER);
		p_titleHolder.add(ST_customNeigh);
		
		JPanel p_buttonHolder = new JPanel();
		p_customNeigh.add(p_buttonHolder, BorderLayout.SOUTH);
		
		JButton btn_saveNeighbourhood = new JButton("Save Neighbourhood");
		btn_saveNeighbourhood.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				p_customNeigh.validate();
				neighbourhood = new String[11][11];
				for (int w = 0; w < 11; w++){
					String[] currentLine = {"","","","","","","","","","",""};
					for (int h = 0; h < 11; h++){
						if (table_Neigh.getValueAt(w,h) == null || table_Neigh.getValueAt(w,h).toString().isEmpty()) {
							currentLine[h] ="";
						} else if (w == 5 && h == 5) {
							currentLine[h] = "O";
						} else if (table_Neigh.getValueAt(w,h).toString().contains("1")){
							currentLine[h] = "1";
						}
					}
					neighbourhood[w] = currentLine;
				}
				
			}
		});
		p_buttonHolder.add(btn_saveNeighbourhood);
		
		JPanel p_tableContainer = new JPanel();
		p_customNeigh.add(p_tableContainer, BorderLayout.CENTER);
		p_tableContainer.setLayout(new BorderLayout(0, 0));
		
		JLabel ST_cellRepresentation = new JLabel("O represents the cells whos neighbourhood is being calculated.");
		ST_cellRepresentation.setHorizontalAlignment(SwingConstants.CENTER);
		p_tableContainer.add(ST_cellRepresentation, BorderLayout.NORTH);
		
		JLabel ST_neighbourhoodRepresentation = new JLabel("Enter 1 into each cell you wish to use as its neighbourhood.");
		ST_neighbourhoodRepresentation.setHorizontalAlignment(SwingConstants.CENTER);
		p_tableContainer.add(ST_neighbourhoodRepresentation, BorderLayout.SOUTH);
		
		JPanel p_tableContainer2 = new JPanel();
		p_tableContainer.add(p_tableContainer2, BorderLayout.CENTER);
		p_tableContainer2.setLayout(new BoxLayout(p_tableContainer2, BoxLayout.Y_AXIS));
		
		table_Neigh = new JTable(11,11) {
			@Override
	        public Component prepareRenderer(TableCellRenderer renderer, int row,
	                int column) {
	            JComponent component = (JComponent) super.prepareRenderer(renderer, row, column);  

	            if(String.valueOf(getValueAt(row, column)).contains("1")) {
	                component.setBackground(Color.GRAY);
	            } else if(String.valueOf(getValueAt(row, column)).contains("O")){
	                component.setBackground(Color.GREEN);
	            } else {
	            	component.setBackground(Color.WHITE);
	            }

	            return component;
	        }
		};
		p_tableContainer2.add(table_Neigh);
		table_Neigh.setCellSelectionEnabled(true);
		table_Neigh.setToolTipText("Select cells around center (The cell whos state is being calculated) which will be used in the calculation of the cells state.");
		
		table_Neigh.addComponentListener(new ComponentAdapter(){

		    @Override
		    public void componentResized(ComponentEvent e){
		        //Get new JTable component size
		    	int rowCount = table_Neigh.getRowCount();
		    	int colCount = table_Neigh.getColumnCount();
		    	
		        Dimension size = getSize();
		        
		        int cellSize;

		        //Check if height or width is the limiting factor and set cell size accordingly
		        if (size.height / rowCount > size.width / colCount){
		            cellSize = size.width / colCount;
		        }
		        else{
		            cellSize = size.height / rowCount;
		        }
		        
		        cellSize = (cellSize / 2)-10;
		        
		        //Set new row height to our new size
		        table_Neigh.setRowHeight(cellSize);
		        
		        //Set new column width to our new size
		        for (int i = 0; i < colCount; i++){
		        	table_Neigh.getColumnModel().getColumn(i).setMaxWidth(cellSize);
		        }
		    }
		});
		
		table_Neigh.getModel().setValueAt("O",5 ,5);
		
		JPanel p_customStates = new JPanel();
		p_customSettings.add(p_customStates, "STATES");
		p_customStates.setLayout(new BorderLayout(0, 0));
		
		JPanel p_tableHolder1 = new JPanel();
		p_customStates.add(p_tableHolder1, BorderLayout.NORTH);
		
		JLabel ST_customStates = new JLabel("Create Custom States (Requires custom rules if used):");
		p_tableHolder1.add(ST_customStates);
		
		JPanel p_createStates = new JPanel();
		p_customStates.add(p_createStates, BorderLayout.CENTER);
		p_createStates.setLayout(new GridLayout(0, 1, 0, 5));
		
		JPanel panel_1 = new JPanel();
		p_createStates.add(panel_1);
		panel_1.setLayout(new GridLayout(0, 1, 0, 0));
		
		JLabel ST_CustomStateRules = new JLabel("State 0 must be the base state (The state cells are in by default).");
		panel_1.add(ST_CustomStateRules);
		ST_CustomStateRules.setHorizontalAlignment(SwingConstants.CENTER);
		
		JLabel ST_CustomStateRules2 = new JLabel("For example, the base state in Conways Game of Life is dead.");
		ST_CustomStateRules2.setHorizontalAlignment(SwingConstants.CENTER);
		panel_1.add(ST_CustomStateRules2);
		
		JLabel ST_SelectState = new JLabel(" Select a State:");
		p_createStates.add(ST_SelectState);
		
		cb_State = new JComboBox();
		p_createStates.add(cb_State);
		cb_State.addActionListener (new ActionListener () {
		    public void actionPerformed(ActionEvent e) {
		    	
		    	selectedState = cb_State.getSelectedIndex();
		    	
		    	if (selectedState < 0) {
		    		selectedState = 0;
		    	}
		    	
		    	if (cb_State.getSelectedItem() == null) {
		    		vt_currentlySelectedState.setText("0");
		    	} else {
		    		vt_currentlySelectedState.setText(String.valueOf(selectedState));
		    	}
		    	
		    	tf_stateName.setText(stateNames[selectedState]);
		    	
		    	tf_stateColour.setText(stateColours[selectedState]);
		    	
		    	cb_State.removeAllItems();
				for (int i = 0; i < numStates; i++){ 
					if (cb_State.getItemCount() < numStates) {
						cb_State.addItem(i);
					}
				}
				
				int rValue = Integer.parseInt(stateColours[selectedState].substring(1,3),16);
				int gValue = Integer.parseInt(stateColours[selectedState].substring(3,5),16);
				int bValue = Integer.parseInt(stateColours[selectedState].substring(5,7),16);
				
				Color stateColour = new Color(rValue,gValue,bValue);
				
				colourDemo.setBackground(stateColour);
		    }
		});
		
		JSeparator separator_2 = new JSeparator();
		p_createStates.add(separator_2);
		
		JPanel panel_4 = new JPanel();
		p_createStates.add(panel_4);
		panel_4.setLayout(new GridLayout(0, 2, 0, 0));
		
		JLabel ST_CurrentlySelectedState = new JLabel(" Currently Selected State:");
		panel_4.add(ST_CurrentlySelectedState);
		
		vt_currentlySelectedState = new JLabel("None");
		panel_4.add(vt_currentlySelectedState);
		
		JLabel ST_StateName = new JLabel(" State Name:");
		p_createStates.add(ST_StateName);
		
		tf_stateName = new JTextField();
		p_createStates.add(tf_stateName);
		tf_stateName.setColumns(10);
		
		JLabel ST_StateColour = new JLabel(" State Colour Hexadecimal (Eg: #111111):");
		p_createStates.add(ST_StateColour);
		
		tf_stateColour = new JTextField();
		p_createStates.add(tf_stateColour);
		tf_stateColour.setColumns(10);
		
		JPanel p_colourPreview = new JPanel();
		p_createStates.add(p_colourPreview);
		p_colourPreview.setLayout(new BorderLayout(0, 0));
		
		JLabel ST_ColourPreview = new JLabel(" Colour Preview:  ");
		p_colourPreview.add(ST_ColourPreview, BorderLayout.WEST);
		
		colourDemo = new JPanel();
		colourDemo.setBackground(new Color(0, 0, 0));
		p_colourPreview.add(colourDemo, BorderLayout.CENTER);
		
		JButton btn_updatePreview = new JButton("Update Preview");
		btn_updatePreview.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				String newStateColour = tf_stateColour.getText();
				
				int rValue = Integer.parseInt(newStateColour.substring(1,3),16);
				int gValue = Integer.parseInt(newStateColour.substring(3,5),16);
				int bValue = Integer.parseInt(newStateColour.substring(5,7),16);
				
				Color stateColour = new Color(rValue,gValue,bValue);
				
				colourDemo.setBackground(stateColour);
				
			}
		});
		p_colourPreview.add(btn_updatePreview, BorderLayout.EAST);
		
		JPanel p_stateButtons = new JPanel();
		p_createStates.add(p_stateButtons);
		p_stateButtons.setLayout(new GridLayout(0, 2, 0, 0));
		
		JButton btn_addState = new JButton("Add State (Ignores Selected)");
		btn_addState.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				if (tf_stateColour.getText().length() == 7) {
					numStates = numStates + 1;
					String[] newStateNames = new String[numStates];
					String[] newStateColours = new String[numStates];
					
					
					newStateNames[numStates-1] = tf_stateName.getText();
					newStateColours[numStates-1] = tf_stateColour.getText();
					
					for (int i = 0; i < stateNames.length; i++){
						newStateNames[i] = stateNames[i];
						newStateColours[i] = stateColours[i];
					}
					
					stateNames = newStateNames;
					stateColours = newStateColours;
					
					updateCreateStates (cb_State, tf_stateName, tf_stateColour, colourDemo, stateNames, stateColours, numStates, vt_currentlySelectedState, 
							selectedState);
				}
			}
		});
		p_stateButtons.add(btn_addState);
		
		JButton btn_updateState = new JButton("Update State");
		btn_updateState.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				stateNames[selectedState] = tf_stateName.getText();
				stateColours[selectedState] = tf_stateColour.getText();
				
				updateCreateStates (cb_State, tf_stateName, tf_stateColour, colourDemo, stateNames, stateColours, numStates, vt_currentlySelectedState, 
						selectedState);
			}
		});
		p_stateButtons.add(btn_updateState);
		
		JButton btn_deleteState = new JButton("Delete State");
		btn_deleteState.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				numStates = numStates - 1;
				String[] newStateNames = new String[numStates];
				String[] newStateColours = new String[numStates];
				
				int currentPosition = 0;
				for (int i = 0; i < stateNames.length; i++){
					if (i != selectedState) {
						newStateNames[currentPosition] = stateNames[i];
						newStateColours[currentPosition] = stateColours[i];
						currentPosition = currentPosition + 1;
					}
				}
				
				stateNames = newStateNames;
				stateColours = newStateColours;
				
				updateCreateStates (cb_State, tf_stateName, tf_stateColour, colourDemo, stateNames, stateColours, numStates, vt_currentlySelectedState, 
						selectedState);
			}
		});
		p_createStates.add(btn_deleteState);
		
		JPanel p_customRules = new JPanel();
		p_customSettings.add(p_customRules, "RULES");
		p_customRules.setLayout(new BorderLayout(0, 0));
		
		JPanel p_titleHolder2 = new JPanel();
		p_customRules.add(p_titleHolder2, BorderLayout.NORTH);
		
		JLabel ST_CustomRules = new JLabel("Create Custom Rules (Cannot Have 0 Rules):");
		p_titleHolder2.add(ST_CustomRules);
		
		JPanel p_createRules = new JPanel();
		p_customRules.add(p_createRules, BorderLayout.CENTER);
		p_createRules.setLayout(new GridLayout(0, 1, 5, 5));
		
		JLabel ST_currentRule = new JLabel(" Select Existing Rule (Ignored if Add Rule Used):");
		p_createRules.add(ST_currentRule);
		
		cb_currentRule = new JComboBox();
		p_createRules.add(cb_currentRule);
		cb_currentRule.addActionListener (new ActionListener () {
		    public void actionPerformed(ActionEvent e) {
		    	currentRuleCreate = new String[rules.length];
		    	
		    	selectedRule = cb_currentRule.getSelectedIndex();
		    	String selectedRuleString = String.valueOf(cb_currentRule.getSelectedItem());
		    	
		    	if (cb_currentRule.getSelectedItem() == null) {
		    		vt_currentState.setText(Arrays.toString(rules[0]));
		    	} else {
		    		vt_currentState.setText(selectedRuleString);
		    	}
		    	
		    	if (selectedRule < 0) {
		    		selectedRule = 0;
		    	}
		    	
		    	for (int i = 0; i < rules.length; i++){
					currentRuleCreate[i] = Arrays.toString(rules[i]);
				}
				
				cb_currentRule.removeAllItems();
				for (int i = 0; i < currentRuleCreate.length; i++){
					if (cb_currentRule.getItemCount() < rules.length) {
						cb_currentRule.addItem(currentRuleCreate[i]);
					}
				}
				
				cb_mainRule.removeAllItems();
				cb_mainRule.addItem(rules[selectedRule][0]);
				for (int i = 0; i < numStates; i++){
					if (i != Integer.valueOf(rules[selectedRule][0])) {
						cb_mainRule.addItem(i);
					}
				}
				
				cb_secondRule.removeAllItems();
				cb_secondRule.addItem(rules[selectedRule][1]);
				for (int i = 0; i < numStates; i++){
					if (i != Integer.valueOf(rules[selectedRule][1])) {
						cb_secondRule.addItem(i);
					}
				}
				
				String[] interactionTypes = new String[]{"<",">","="};
				cb_interactionType.removeAllItems();
				cb_interactionType.addItem(rules[selectedRule][2]);
				for (int i = 0; i < interactionTypes.length; i++){
					if (interactionTypes[i] != rules[selectedRule][2]) {
						cb_interactionType.addItem(interactionTypes[i]);
					}
				}
				
				tf_comparisonNumber.setText(rules[selectedRule][3]);
				
				cb_resultantState.removeAllItems();
				cb_resultantState.addItem(rules[selectedRule][4]);
				for (int i = 0; i < numStates; i++){
					if (i != Integer.valueOf(rules[selectedRule][4])) {
						cb_resultantState.addItem(i);
					}
				}
		    	
		    }
		});
		
		JSeparator separator_1 = new JSeparator();
		p_createRules.add(separator_1);
		
		JPanel panel_3 = new JPanel();
		p_createRules.add(panel_3);
		panel_3.setLayout(new GridLayout(0, 2, 0, 0));
		
		JLabel ST_SelectedState = new JLabel(" Currently Selected Rule:");
		panel_3.add(ST_SelectedState);
		
		vt_currentState = new JLabel("None");
		panel_3.add(vt_currentState);
		
		JLabel ST_Rule = new JLabel(" Select State of Cell:");
		p_createRules.add(ST_Rule);
		
		cb_mainRule = new JComboBox();
		p_createRules.add(cb_mainRule);
		
		JLabel ST_SecondRule = new JLabel(" Select State in Neighbourhood to be Counted:");
		p_createRules.add(ST_SecondRule);
		
		cb_secondRule = new JComboBox();
		p_createRules.add(cb_secondRule);
		
		JLabel ST_RuleInteraction = new JLabel(" Form of Interaction Between Counted State and Comparison Number:");
		p_createRules.add(ST_RuleInteraction);
		
		
		cb_interactionType = new JComboBox();
		p_createRules.add(cb_interactionType);
		
		JLabel ST_ComparisonNumber = new JLabel(" Comparison Number to be Compared to Counted State:");
		p_createRules.add(ST_ComparisonNumber);
		
		tf_comparisonNumber = new JTextField();
		p_createRules.add(tf_comparisonNumber);
		tf_comparisonNumber.setColumns(10);
		
		JLabel ST_ResultantState = new JLabel(" Resultant State if Comparison True:");
		p_createRules.add(ST_ResultantState);
		
		cb_resultantState = new JComboBox();
		p_createRules.add(cb_resultantState);
		
		JPanel panel_2 = new JPanel();
		p_createRules.add(panel_2);
		panel_2.setLayout(new GridLayout(0, 3, 0, 0));
		
		JButton btn_addRule = new JButton("Add");
		panel_2.add(btn_addRule);
		
		JButton btn_updateRule = new JButton("Update");
		btn_updateRule.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				try {

					String cellState = String.valueOf(cb_mainRule.getSelectedItem());;
					String stateCounted = String.valueOf(cb_secondRule.getSelectedItem());
					String ruleType = String.valueOf(cb_interactionType.getSelectedItem());
					String comparisonNumber = tf_comparisonNumber.getText();
					int compNumberTest = Integer.valueOf(comparisonNumber);
					String resultantState = String.valueOf(cb_resultantState.getSelectedItem());
					
					String[] newRule = {cellState, stateCounted, ruleType, comparisonNumber, resultantState};
					
					rules[selectedRule] = newRule;
					
					updateCreateRules (currentRuleCreate, selectedRule, rules, cb_currentRule, cb_mainRule, 
							cb_secondRule, cb_interactionType, tf_comparisonNumber, cb_resultantState, numStates, vt_currentState);
					
				} catch(Exception error){
					System.out.print("Comparison number not number.");
				}
				
			}
		});
		panel_2.add(btn_updateRule);
		
		JButton btn_deleteRule = new JButton("Delete");
		btn_deleteRule.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				if (rules.length != 1) {
					String[][] newRules = new String[rules.length - 1][5];
					int currentRule = 0;
					for (int i = 0; i < rules.length; i++){
						if (selectedRule != i) {
							newRules[currentRule] = rules[i];
							currentRule = currentRule + 1;
						}
					}
					
					rules = newRules;
					
					updateCreateRules (currentRuleCreate, selectedRule, rules, cb_currentRule, cb_mainRule, 
							cb_secondRule, cb_interactionType, tf_comparisonNumber, cb_resultantState, numStates, vt_currentState);
				}  else {
					System.out.println("Error. Cannot have 0 rules.");
				}
			}
		});
		panel_2.add(btn_deleteRule);
		btn_addRule.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				try {
					String cellState = String.valueOf(cb_mainRule.getSelectedItem());;
					String stateCounted = String.valueOf(cb_secondRule.getSelectedItem());
					String ruleType = String.valueOf(cb_interactionType.getSelectedItem());
					String comparisonNumber = tf_comparisonNumber.getText();
					int compNumberTest = Integer.valueOf(comparisonNumber);
					String resultantState = String.valueOf(cb_resultantState.getSelectedItem());
					
					String[] newRule = {cellState, stateCounted, ruleType, comparisonNumber, resultantState};
					
					String[][] newRules = new String[rules.length + 1][5];
					
					newRules[rules.length] = newRule;
					
					for (int i = 0; i < rules.length; i++){
						newRules[i] = rules[i];
					}
					
					rules = newRules;
					
					updateCreateRules (currentRuleCreate, selectedRule, rules, cb_currentRule, cb_mainRule, 
							cb_secondRule, cb_interactionType, tf_comparisonNumber, cb_resultantState, numStates, vt_currentState);
					
				} catch(Exception error){
					System.out.print("Comparison number not number.");
				}
			}
		});
		btn_loadPreset.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			}
		});
		
		JPanel p_Display = new JPanel();
		p_Display.setBorder(new MatteBorder(1, 0, 0, 1, (Color) new Color(0, 0, 0)));
		p_Master.add(p_Display, BorderLayout.CENTER);
		p_Display.setLayout(new BorderLayout(0, 0));
		
		p_simControl = new JPanel();
		p_simControl.setBorder(new MatteBorder(1, 0, 1, 1, (Color) new Color(0, 0, 0)));
		p_Display.add(p_simControl, BorderLayout.SOUTH);
		p_simControl.setLayout(new GridLayout(0, 4, 5, 5));
		
		JPanel panel = new JPanel();
		p_simControl.add(panel);
		panel.setLayout(new GridLayout(0, 2, 0, 0));
		
		JButton btn_start = new JButton("Start");
		panel.add(btn_start);
		
		JButton btn_stop = new JButton("Stop");
		panel.add(btn_stop);
		btn_stop.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				isRunning = false;
			}
		});
		btn_start.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (isRunning) {
					try {
						isRunning = true;
						
						simGrid = calculateSimGrid(simulationTable, width, height);
						
						if (newSaveGrid) {
							savedSimGrid = calculateSimGrid(simulationTable, width, height);
							newSaveGrid = false;
						}
						
						relativeNeighbourhood = convertNeighbourhood(neighbourhood);
						
						sortedRules = sortRules(rules, numStates);
						
						simGrid = calculateSimTick(relativeNeighbourhood, simGrid, numStates, sortedRules, width, height, edgeType);

						updateSim(simulationTable, p_Sim, simGrid, width, height, p_simControl, vt_CurrentTick);
						
						try {
							int newTickTime = Integer.valueOf(tickTime.substring(2));
							timer = new Timer((newTickTime*100),this);
						} catch(Exception error) {
							timer = new Timer((Integer.valueOf(tickTime)*1000),this);
						}
						
						timer.setRepeats(false);
						timer.start();
						
						if (!isRunning) {
							timer.stop();
						}
							
					}  catch(Exception error){
						System.out.print("Start Error");
						error.printStackTrace();
					}
				} else {
					isRunning = true;
				}
			}
		});
		
		JButton btn_randomiseSeed = new JButton("Randomise Seed");
		btn_randomiseSeed.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				newSaveGrid = true;
				try {
					for (int w = 0; w < width; w++){
						for (int h = 0; h < height; h++){
								simulationTable.getModel().setValueAt("",w ,h);
							}
						}
			
					for (int w = 0; w < width; w++){
						for (int h = 0; h < height; h++){
							int state = (int)(Math.random()* (numStates));
							//if (state != 0) {
								simulationTable.getModel().setValueAt(state,w ,h);
							//}
						}
					}
				} catch(Exception error){
					System.out.print("Element not found.");
				}
				vt_CurrentTick.setText(String.valueOf(0));
				p_simControl.validate();
			}
		});
		
		JButton btn_restart = new JButton("Restart");
		btn_restart.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				
				if (savedSimGrid != null) {
					
					for (int w = 0; w < width; w++){
						for (int h = 0; h < height; h++){

							simulationTable.setValueAt(savedSimGrid[w][h],w,h);
							
						}
					}
					
					vt_CurrentTick.setText(String.valueOf(0));
					
				}
			}
		});
		p_simControl.add(btn_restart);
		
		JLabel ST_TickTime = new JLabel("Set Time Per Tick (Secs):");
		p_simControl.add(ST_TickTime);
		
		JPanel p_currentTick = new JPanel();
		p_simControl.add(p_currentTick);
		p_currentTick.setLayout(new GridLayout(0, 2, 0, 0));
		
		JLabel ST_CurrentTick = new JLabel("Current Tick:");
		p_currentTick.add(ST_CurrentTick);
		
		vt_CurrentTick = new JLabel("0");
		p_currentTick.add(vt_CurrentTick);
		vt_CurrentTick.setHorizontalAlignment(SwingConstants.CENTER);
		
		JButton btn_blankSeed = new JButton("Blank Seed");
		btn_blankSeed.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				newSaveGrid = true;
				try {
					for (int w = 0; w < width; w++){
						for (int h = 0; h < height; h++){
							
							simulationTable.getModel().setValueAt("0",w ,h);
							
						}
					}
				} catch(Exception error){
					System.out.print("Element not found.");
				}
				
				vt_CurrentTick.setText(String.valueOf(0));
				p_simControl.validate();
			}
		});
		p_simControl.add(btn_blankSeed);
		p_simControl.add(btn_randomiseSeed);
		
		String[] tickTimes = {"0.1","0.2","0.3","0.4","0.5","0.6","0.7","0.8","0.9","1","2","3","4","5","6","7","8","9","10","11","12","13","14","15",
				"16","17","18","19","20","21","22","23","24","25","26","27","28","29","30"};
		
		JPanel p_updateTickTime = new JPanel();
		p_simControl.add(p_updateTickTime);
		p_updateTickTime.setLayout(new BorderLayout(0, 0));
		JComboBox cb_tickTime = new JComboBox(tickTimes);
		p_updateTickTime.add(cb_tickTime);
		
		JButton btn_updateTickTime = new JButton("Update");
		btn_updateTickTime.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String selectedTickTime = cb_tickTime.getSelectedItem().toString();
				vt_tickTime.setText(selectedTickTime);
				tickTime = selectedTickTime;
			}
		});
		p_updateTickTime.add(btn_updateTickTime, BorderLayout.EAST);
		
		JPanel p_timePerTick = new JPanel();
		p_simControl.add(p_timePerTick);
		p_timePerTick.setLayout(new GridLayout(0, 2, 0, 0));
		
		JLabel ST_TickTimeDisplay = new JLabel("Time Per Tick:");
		p_timePerTick.add(ST_TickTimeDisplay);
		
		vt_tickTime = new JLabel("1");
		vt_tickTime.setHorizontalAlignment(SwingConstants.CENTER);
		p_timePerTick.add(vt_tickTime);
		
		JScrollPane p_simScroller = new JScrollPane();
		p_Display.add(p_simScroller, BorderLayout.CENTER);
		
		p_Sim = new JPanel();
		p_simScroller.setViewportView(p_Sim);
		p_Sim.setBorder(new MatteBorder(0, 0, 0, 0, (Color) new Color(0, 0, 0)));
		p_Sim.setLayout(new GridLayout(1, 0, 0, 0));
		
		vt_simDetails = new JLabel("State Values Listed Here");
		vt_simDetails.setHorizontalAlignment(SwingConstants.CENTER);
		p_simScroller.setColumnHeaderView(vt_simDetails);
		
		cl = (CardLayout)(p_customSettings.getLayout());
	}
	
	public static String[][] calculateSimGrid (JTable simulationTable, int width, int height) {
		String[][] simGrid = new String[width][height];
		for (int w = 0; w < width; w++){
			String[] currentLine = new String[width];
			for (int h = 0; h < height; h++){
				if (simulationTable.getValueAt(w,h) == null || simulationTable.getValueAt(w,h).toString().isEmpty()) {
					currentLine[h] ="";
				} else {
					currentLine[h] = simulationTable.getValueAt(w,h).toString();
				}
			}
			simGrid[w] = currentLine;
		}
		
		return simGrid;
	}
	
	public static int[][] convertNeighbourhood(String[][] neighbourhood){
		
		int neighbourhoodSize = 0;
		
		for (int w = 0; w < 11; w++){
			for (int h = 0; h < 11; h++){
				if (neighbourhood[w][h] == "1") {
					neighbourhoodSize = neighbourhoodSize + 1;
				}
			}
		}
		
		int[][] neighbourhoodRelativeLocation = new int[neighbourhoodSize][2];
		
		int i = 0;
		for (int w = 0; w < 11; w++){
			for (int h = 0; h < 11; h++){
				int[] currentLine = new int[2];
				if (neighbourhood[w][h] == "1") {
					int widthFromCell = w;
					int heightFromCell = h;
					
					if (widthFromCell < 5) {
						widthFromCell = (5 - widthFromCell) * -1;
					} else {
						widthFromCell = widthFromCell - 5;
					}
					
					if (heightFromCell < 5) {
						heightFromCell = (5 - heightFromCell) * -1;
					} else {
						heightFromCell = heightFromCell - 5;
					}
					
					currentLine[0] = (widthFromCell);
					currentLine[1] = (heightFromCell);
					neighbourhoodRelativeLocation[i] = currentLine;
					i = i + 1;
				}
			}
		}
		
		return neighbourhoodRelativeLocation;
	}
	
	public static String[][] sortRules (String[][] rules, int numStates){
		int numRules = 0;
		
		for (int i = 0; i < rules.length; i++){
			numRules = numRules + 1;
		}
		
		String[][] sortedRules = new String[numRules][5];
		
		int[] statesList = new int[numStates];
		
		for (int i = 0; i < statesList.length; i++){
			statesList[i] = i;
		}
		
		int currentRule = 0;
		
		for (int s = 0; s < statesList.length; s++){ 
			for (int i = 0; i < rules.length; i++){ 
				if (Integer.valueOf(rules[i][0]) == statesList[s]) {
					
					if (rules[i][2] == ">") {
						sortedRules[currentRule] = rules[i];
						currentRule = currentRule + 1;
					}
					
				}
			}
			for (int i = 0; i < rules.length; i++){ 
				if (Integer.valueOf(rules[i][0]) == statesList[s]) {
					
					if (rules[i][2] == "<") {
						sortedRules[currentRule] = rules[i];
						currentRule = currentRule + 1;
					}
					
				}
			}
			for (int i = 0; i < rules.length; i++){ 
				if (Integer.valueOf(rules[i][0]) == statesList[s]) {
					
					if (rules[i][2] == "=") {
						sortedRules[currentRule] = rules[i];
						currentRule = currentRule + 1;
					}
					
				}
			}
		}
		
		boolean notSorted = true;
		
		while (notSorted){
			boolean sorted = true;
			
			for (int i = 0; i < sortedRules.length; i++){ 
			
				try {
					
					if (sortedRules[i][2] == sortedRules[i+1][2]) {
						if (sortedRules[i][2] == "<") {
							if (Integer.valueOf(sortedRules[i][3]) < Integer.valueOf(sortedRules[i+1][3])) {
								
								String[] current = sortedRules[i];
								sortedRules[i] = sortedRules[i+1];
								sortedRules[i+1] = current;
								sorted = false;
								
							}
						} else if (sortedRules[i][2] == ">") {
							if (Integer.valueOf(sortedRules[i][3]) > Integer.valueOf(sortedRules[i+1][3])) {
								
								String[] current = sortedRules[i];
								sortedRules[i] = sortedRules[i+1];
								sortedRules[i+1] = current;
								sorted = false;
								
							}
						}
					}
					
				} catch (Exception error) {}
			}
			if (sorted) {
				notSorted = false;
			}
		}
		
		return sortedRules;
	}
	
	public static String[][] calculateSimTick (int[][] relativeNeighbourhood, String[][] simGrid, int numStates, String[][] rules, int width, int height, String edgeType) {
		
		int[] statesList = new int[numStates];
		String[][] newSimGrid = new String[width][height];
		
		for (int i = 0; i < statesList.length; i++){
			statesList[i] = i;
		}
		
		for (int w = 0; w < width; w++){
			for (int h = 0; h < height; h++){
				int[] totalStateType = new int[numStates];
				for (int i = 0; i < relativeNeighbourhood.length; i++){

					int xOffset = relativeNeighbourhood[i][0];
					int yOffset = relativeNeighbourhood[i][1];
					int xFinal = w + xOffset;
					int yFinal = h + yOffset;
					
					for (int state = 0; state < numStates; state++) {
						
						if (xFinal > -1 && xFinal < width && yFinal > -1 && yFinal < width) {

							if ((Integer.valueOf(simGrid[xFinal][yFinal]) - state) == 0) {
								totalStateType[state] = totalStateType[state] + 1;
							}
						}else {
							if (state == 0 && edgeType.contains("Dead")) {
								totalStateType[state] = totalStateType[state] + 1;
							} else if (edgeType.contains("Looping")) {
								if (xFinal >= width) {
									xFinal = xFinal - width;
								} else if (xFinal < 0) {
									xFinal = width + xFinal;
								}
								
								if (yFinal >= height) {
									yFinal = yFinal - height;
								} else if (yFinal < 0) {
									yFinal = height + yFinal;
								}
								
								if ((Integer.valueOf(simGrid[xFinal][yFinal]) - state) == 0) {
									totalStateType[state] = totalStateType[state] + 1;
								}
							} 
						}
					}
				}
				
				// Code for calculating CELL STATE goes here.
				String cellState = simGrid[w][h];
			
				String newCellState = "";
				
				for (int i = 0; i < rules.length; i++){
					if (Integer.valueOf(rules[i][0]) == Integer.valueOf(cellState)) {
						
						if (rules[i][2] == "<") {
							
							if (totalStateType[Integer.valueOf(rules[i][1])] < Integer.valueOf(rules[i][3])) {
								newCellState = rules[i][4];
							}
							
						} else if (rules[i][2] == ">") {
								
							if (totalStateType[Integer.valueOf(rules[i][1])] > Integer.valueOf(rules[i][3])) {
									newCellState = rules[i][4];
							}
								
						} else if (rules[i][2] == "=") {
								
							if (totalStateType[Integer.valueOf(rules[i][1])] == Integer.valueOf(rules[i][3])) {
									newCellState = rules[i][4];
							}
						} 
					}
				}
				
				if (newCellState == "") {
					newCellState = simGrid[w][h];
				}
				
				newSimGrid[w][h] = newCellState;
				
			}
		}
		
		return newSimGrid;
	}
	
	public static void updateSim (JTable simulationTable, JPanel p_Sim, String[][] simGrid, int width, int height, JPanel p_simControl, JLabel vt_CurrentTick) {
		for (int w = 0; w < width; w++){
			for (int h = 0; h < height; h++){

				simulationTable.setValueAt(simGrid[w][h],w,h);
				
			}
		}
		
		int currentTick = Integer.valueOf(vt_CurrentTick.getText());
		currentTick = currentTick + 1;
		vt_CurrentTick.setText(String.valueOf(currentTick));
		
		p_Sim.validate();
		p_simControl.validate();
		simulationTable.validate();
	}
	
	public static void updateCreateRules (String[] currentRuleCreate, int selectedRule, String[][] rules, JComboBox cb_currentRule, 
			JComboBox cb_mainRule, JComboBox cb_secondRule, JComboBox cb_interactionType, JTextField tf_comparisonNumber, 
			JComboBox cb_resultantState, int numStates, JLabel vt_currentState) {
		
		selectedRule = cb_currentRule.getSelectedIndex();
    	
    	vt_currentState.setText(Arrays.toString(rules[0]));
		
		currentRuleCreate = new String[rules.length];
		selectedRule = 0;
		
		for (int i = 0; i < rules.length; i++){
			currentRuleCreate[i] = Arrays.toString(rules[i]);
		}
		

		cb_currentRule.removeAllItems();
		for (int i = 0; i < currentRuleCreate.length; i++){
			if (cb_currentRule.getItemCount() < rules.length) {
				cb_currentRule.addItem(currentRuleCreate[i]);
			}
		}

		
		cb_mainRule.removeAllItems();
		cb_mainRule.addItem(rules[0][0]);
		for (int i = 0; i < numStates; i++){
			if (i != Integer.valueOf(rules[0][0])) {
				cb_mainRule.addItem(i);
			}
		}
		
		cb_secondRule.removeAllItems();
		cb_secondRule.addItem(rules[0][1]);
		for (int i = 0; i < numStates; i++){
			if (i != Integer.valueOf(rules[0][1])) {
				cb_secondRule.addItem(i);
			}
		}
		
		String[] interactionTypes = new String[]{"<",">","="};
		cb_interactionType.removeAllItems();
		cb_interactionType.addItem(rules[0][2]);
		for (int i = 0; i < interactionTypes.length; i++){
			if (interactionTypes[i] != rules[0][2]) {
				cb_interactionType.addItem(interactionTypes[i]);
			}
		}
		
		tf_comparisonNumber.setText(rules[0][3]);
		
		cb_resultantState.removeAllItems();
		cb_resultantState.addItem(rules[0][4]);
		for (int i = 0; i < numStates; i++){
			if (i != Integer.valueOf(rules[0][4])) {
				cb_resultantState.addItem(i);
			}
		}
		
	}
	
	public static void updateCreateStates (JComboBox cb_State, JTextField tf_stateName, 
			JTextField tf_stateColour, JPanel colourDemo, String[] stateNames, String[] stateColours,
			int numStates, JLabel vt_currentlySelectedState, int selectedState) {
		
		selectedState = 0;
		
		cb_State.removeAllItems();
		for (int i = 0; i < numStates; i++){ 
			if (cb_State.getItemCount() < numStates) {
				cb_State.addItem(i);
			}
		}
		
		vt_currentlySelectedState.setText("0");
		
		tf_stateName.setText(stateNames[0]);
		tf_stateColour.setText(stateColours[0]);
		
		int rValue = Integer.parseInt(stateColours[0].substring(1,3),16);
		int gValue = Integer.parseInt(stateColours[0].substring(3,5),16);
		int bValue = Integer.parseInt(stateColours[0].substring(5,7),16);
		
		Color stateColour = new Color(rValue,gValue,bValue);
		
		colourDemo.setBackground(stateColour);
	}
	
	public static Color[] calculateStateColours (String[] stateColours, int numStates) {
		Color[] stateColors = new Color[numStates];
		
		for (int i = 0; i < numStates; i++){ 
			
			int rValue = Integer.parseInt(stateColours[i].substring(1,3),16);
			int gValue = Integer.parseInt(stateColours[i].substring(3,5),16);
			int bValue = Integer.parseInt(stateColours[i].substring(5,7),16);
			
			Color stateColour = new Color(rValue,gValue,bValue);
			
			stateColors[i] = stateColour;
		}
		
		return stateColors;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		simGrid = calculateSimTick(relativeNeighbourhood, simGrid, numStates, sortedRules, width, height, edgeType);
			
		updateSim(simulationTable, p_Sim, simGrid, width, height, p_simControl, vt_CurrentTick);
		
		if (!isRunning) {
			timer.stop();
		}
	}
}

