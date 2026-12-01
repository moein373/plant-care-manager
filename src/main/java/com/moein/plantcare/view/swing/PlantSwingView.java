package com.moein.plantcare.view.swing;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class PlantSwingView extends JFrame {

	private static final long serialVersionUID = 1L;

	private JTextField txtId;

	public PlantSwingView() {
		setTitle("Plant Care Manager");
		setBounds(100, 100, 450, 300);

		JPanel contentPane = new JPanel();
		setContentPane(contentPane);
		contentPane.setLayout(new GridBagLayout());

		JLabel lblId = new JLabel("id");

		GridBagConstraints gbcLblId = new GridBagConstraints();
		gbcLblId.gridx = 0;
		gbcLblId.gridy = 0;

		contentPane.add(lblId, gbcLblId);

		txtId = new JTextField();
		txtId.setName("idTextBox");
		txtId.setColumns(10);

		GridBagConstraints gbcTxtId = new GridBagConstraints();
		gbcTxtId.gridx = 1;
		gbcTxtId.gridy = 0;

		contentPane.add(txtId, gbcTxtId);
	}
}