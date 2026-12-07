
package com.moein.plantcare.app.swing;

import java.awt.EventQueue;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.WindowConstants;

import com.mongodb.MongoClientSettings;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.moein.plantcare.view.swing.PlantSwingView;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class PlantSwingApp implements Callable<Void> {

	private static final Logger LOGGER = Logger.getLogger(PlantSwingApp.class.getName());

	@Option(names = { "--mongo-host" }, description = "MongoDB host address")
	private String mongoHost = "localhost";

	@Option(names = { "--mongo-port" }, description = "MongoDB host port")
	private int mongoPort = 27017;

	@Option(names = { "--db-name" }, description = "Database name")
	private String databaseName = "plantcare";

	@Option(names = { "--db-collection" }, description = "Collection name")
	private String collectionName = "plant";

	public static void main(String[] args) {
		new CommandLine(new PlantSwingApp()).execute(args);
	}

	@Override
	public Void call() {
		EventQueue.invokeLater(() -> {
			MongoClient mongoClient = MongoClients
					.create(MongoClientSettings.builder()
							.applyToClusterSettings(
									settings -> settings.hosts(List.of(new ServerAddress(mongoHost, mongoPort))))
							.build());

			try {
				PlantMongoRepository plantRepository = new PlantMongoRepository(mongoClient, databaseName,
						collectionName);

				PlantSwingView plantSwingView = new PlantSwingView();

				PlantController plantController = new PlantController(plantSwingView, plantRepository);

				plantSwingView.setPlantController(plantController);

				plantSwingView.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

				plantSwingView.addWindowListener(new WindowAdapter() {
					@Override
					public void windowClosed(WindowEvent e) {
						mongoClient.close();
					}
				});

				plantController.allPlants();

				plantSwingView.setVisible(true);

			} catch (RuntimeException e) {
				mongoClient.close();

				LOGGER.log(Level.SEVERE, "Unable to start Plant Care Manager", e);
			}
		});

		return null;
	}
}
