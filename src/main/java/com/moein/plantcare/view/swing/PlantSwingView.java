package com.moein.plantcare.view.swing;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.view.PlantView;

public class PlantSwingView extends JFrame implements PlantView {

	private static final long serialVersionUID = 1L;

	private JTextField txtId;
	private JTextField txtName;
	private JTextField txtLocation;
	private JTextField txtWateringInterval;
	private JTextField txtLastWateredDate;

	private JButton btnAdd;
	private JButton btnDeleteSelected;

	private DefaultListModel<Plant> listPlantsModel;
	private JList<Plant> listPlants;

	private JLabel lblErrorMessage;

	private PlantController plantController;

	public void setPlantController(PlantController plantController) {
		this.plantController = plantController;
	}

	DefaultListModel<Plant> getListPlantsModel() {
		return listPlantsModel;
	}

	public PlantSwingView() {
		setTitle("Plant Care Manager");
		setBounds(100, 100, 600, 450);

		JPanel contentPane = new JPanel();
		setContentPane(contentPane);
		contentPane.setLayout(new GridBagLayout());

		JLabel lblId = new JLabel("id");

		GridBagConstraints gbcLblId = new GridBagConstraints();
		gbcLblId.gridx = 0;
		gbcLblId.gridy = 0;
		gbcLblId.insets = new Insets(5, 5, 5, 5);
		gbcLblId.anchor = GridBagConstraints.WEST;

		contentPane.add(lblId, gbcLblId);

		txtId = new JTextField();
		txtId.setName("idTextBox");
		txtId.setColumns(10);

		GridBagConstraints gbcTxtId = new GridBagConstraints();
		gbcTxtId.gridx = 1;
		gbcTxtId.gridy = 0;
		gbcTxtId.insets = new Insets(5, 5, 5, 5);
		gbcTxtId.fill = GridBagConstraints.HORIZONTAL;

		contentPane.add(txtId, gbcTxtId);

		JLabel lblName = new JLabel("name");

		GridBagConstraints gbcLblName = new GridBagConstraints();
		gbcLblName.gridx = 0;
		gbcLblName.gridy = 1;
		gbcLblName.insets = new Insets(5, 5, 5, 5);
		gbcLblName.anchor = GridBagConstraints.WEST;

		contentPane.add(lblName, gbcLblName);

		txtName = new JTextField();
		txtName.setName("nameTextBox");
		txtName.setColumns(10);

		GridBagConstraints gbcTxtName = new GridBagConstraints();
		gbcTxtName.gridx = 1;
		gbcTxtName.gridy = 1;
		gbcTxtName.insets = new Insets(5, 5, 5, 5);
		gbcTxtName.fill = GridBagConstraints.HORIZONTAL;

		contentPane.add(txtName, gbcTxtName);

		JLabel lblLocation = new JLabel("location");

		GridBagConstraints gbcLblLocation = new GridBagConstraints();
		gbcLblLocation.gridx = 0;
		gbcLblLocation.gridy = 2;
		gbcLblLocation.insets = new Insets(5, 5, 5, 5);
		gbcLblLocation.anchor = GridBagConstraints.WEST;

		contentPane.add(lblLocation, gbcLblLocation);

		txtLocation = new JTextField();
		txtLocation.setName("locationTextBox");
		txtLocation.setColumns(10);

		GridBagConstraints gbcTxtLocation = new GridBagConstraints();
		gbcTxtLocation.gridx = 1;
		gbcTxtLocation.gridy = 2;
		gbcTxtLocation.insets = new Insets(5, 5, 5, 5);
		gbcTxtLocation.fill = GridBagConstraints.HORIZONTAL;

		contentPane.add(txtLocation, gbcTxtLocation);

		JLabel lblWateringInterval = new JLabel("watering interval");

		GridBagConstraints gbcLblWateringInterval = new GridBagConstraints();

		gbcLblWateringInterval.gridx = 0;
		gbcLblWateringInterval.gridy = 3;
		gbcLblWateringInterval.insets = new Insets(5, 5, 5, 5);
		gbcLblWateringInterval.anchor = GridBagConstraints.WEST;

		contentPane.add(lblWateringInterval, gbcLblWateringInterval);

		txtWateringInterval = new JTextField();
		txtWateringInterval.setName("wateringIntervalTextBox");
		txtWateringInterval.setColumns(10);

		GridBagConstraints gbcTxtWateringInterval = new GridBagConstraints();

		gbcTxtWateringInterval.gridx = 1;
		gbcTxtWateringInterval.gridy = 3;
		gbcTxtWateringInterval.insets = new Insets(5, 5, 5, 5);
		gbcTxtWateringInterval.fill = GridBagConstraints.HORIZONTAL;

		contentPane.add(txtWateringInterval, gbcTxtWateringInterval);

		JLabel lblLastWateredDate = new JLabel("last watered date");

		GridBagConstraints gbcLblLastWateredDate = new GridBagConstraints();

		gbcLblLastWateredDate.gridx = 0;
		gbcLblLastWateredDate.gridy = 4;
		gbcLblLastWateredDate.insets = new Insets(5, 5, 5, 5);
		gbcLblLastWateredDate.anchor = GridBagConstraints.WEST;

		contentPane.add(lblLastWateredDate, gbcLblLastWateredDate);

		txtLastWateredDate = new JTextField();
		txtLastWateredDate.setName("lastWateredDateTextBox");
		txtLastWateredDate.setColumns(10);

		GridBagConstraints gbcTxtLastWateredDate = new GridBagConstraints();

		gbcTxtLastWateredDate.gridx = 1;
		gbcTxtLastWateredDate.gridy = 4;
		gbcTxtLastWateredDate.insets = new Insets(5, 5, 5, 5);
		gbcTxtLastWateredDate.fill = GridBagConstraints.HORIZONTAL;

		contentPane.add(txtLastWateredDate, gbcTxtLastWateredDate);

		btnAdd = new JButton("Add");
		btnAdd.setEnabled(false);

		GridBagConstraints gbcBtnAdd = new GridBagConstraints();
		gbcBtnAdd.gridx = 0;
		gbcBtnAdd.gridy = 5;
		gbcBtnAdd.gridwidth = 2;
		gbcBtnAdd.insets = new Insets(5, 5, 5, 5);

		contentPane.add(btnAdd, gbcBtnAdd);

		listPlantsModel = new DefaultListModel<>();
		listPlants = new JList<>(listPlantsModel);
		listPlants.setName("plantList");
		listPlants.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		JScrollPane scrollPane = new JScrollPane(listPlants);

		GridBagConstraints gbcScrollPane = new GridBagConstraints();

		gbcScrollPane.gridx = 0;
		gbcScrollPane.gridy = 6;
		gbcScrollPane.gridwidth = 2;
		gbcScrollPane.insets = new Insets(5, 5, 5, 5);
		gbcScrollPane.fill = GridBagConstraints.BOTH;
		gbcScrollPane.weightx = 1.0;
		gbcScrollPane.weighty = 1.0;

		contentPane.add(scrollPane, gbcScrollPane);

		btnDeleteSelected = new JButton("Delete Selected");
		btnDeleteSelected.setEnabled(false);

		GridBagConstraints gbcBtnDeleteSelected = new GridBagConstraints();

		gbcBtnDeleteSelected.gridx = 0;
		gbcBtnDeleteSelected.gridy = 7;
		gbcBtnDeleteSelected.gridwidth = 2;
		gbcBtnDeleteSelected.insets = new Insets(5, 5, 5, 5);

		contentPane.add(btnDeleteSelected, gbcBtnDeleteSelected);

		lblErrorMessage = new JLabel(" ");
		lblErrorMessage.setName("errorMessageLabel");
		lblErrorMessage.setForeground(Color.RED);

		GridBagConstraints gbcLblErrorMessage = new GridBagConstraints();

		gbcLblErrorMessage.gridx = 0;
		gbcLblErrorMessage.gridy = 8;
		gbcLblErrorMessage.gridwidth = 2;
		gbcLblErrorMessage.insets = new Insets(5, 5, 5, 5);

		contentPane.add(lblErrorMessage, gbcLblErrorMessage);

		KeyAdapter btnAddEnabler = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				btnAdd.setEnabled(!txtId.getText().trim().isEmpty() && !txtName.getText().trim().isEmpty()
						&& !txtLocation.getText().trim().isEmpty() && !txtWateringInterval.getText().trim().isEmpty()
						&& !txtLastWateredDate.getText().trim().isEmpty());
			}
		};

		txtId.addKeyListener(btnAddEnabler);
		txtName.addKeyListener(btnAddEnabler);
		txtLocation.addKeyListener(btnAddEnabler);
		txtWateringInterval.addKeyListener(btnAddEnabler);
		txtLastWateredDate.addKeyListener(btnAddEnabler);

		listPlants.addListSelectionListener(e -> btnDeleteSelected.setEnabled(listPlants.getSelectedIndex() != -1));

		btnAdd.addActionListener(e -> {
			int wateringInterval;

			try {
				wateringInterval = Integer.parseInt(txtWateringInterval.getText());
			} catch (NumberFormatException ex) {
				lblErrorMessage.setText("Invalid watering interval");
				return;
			}

			LocalDate lastWateredDate;

			try {
				lastWateredDate = LocalDate.parse(txtLastWateredDate.getText());
			} catch (DateTimeParseException ex) {
				lblErrorMessage.setText("Invalid last watered date");
				return;
			}

			Plant plant;

			try {
				plant = new Plant(txtId.getText(), txtName.getText(), txtLocation.getText(), wateringInterval,
						lastWateredDate);
			} catch (IllegalArgumentException ex) {
				lblErrorMessage.setText(ex.getMessage());
				return;
			}

			new Thread(() -> plantController.newPlant(plant)).start();
		});

		btnDeleteSelected.addActionListener(e -> {
			Plant plant = listPlants.getSelectedValue();
			new Thread(() -> plantController.deletePlant(plant)).start();
		});
	}

	@Override
	public void showAllPlants(List<Plant> plants) {
		SwingUtilities.invokeLater(() -> plants.stream().forEach(listPlantsModel::addElement));
	}

	@Override
	public void plantAdded(Plant plant) {
		SwingUtilities.invokeLater(() -> {
			listPlantsModel.addElement(plant);
			resetErrorLabel();
		});
	}

	@Override
	public void showError(String message, Plant plant) {
		SwingUtilities.invokeLater(() -> lblErrorMessage.setText(message + ": " + plant));
	}

	@Override
	public void plantRemoved(Plant plant) {
		SwingUtilities.invokeLater(() -> {
			listPlantsModel.removeElement(plant);
			resetErrorLabel();
		});
	}

	private void resetErrorLabel() {
		lblErrorMessage.setText(" ");
	}
}