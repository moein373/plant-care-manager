package com.moein.plantcare.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JButtonFixture;
import org.assertj.swing.fixture.JTextComponentFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;

@RunWith(GUITestRunner.class)
public class PlantSwingViewTest extends AssertJSwingJUnitTestCase {

	private static final int TIMEOUT = 5000;

	private FrameFixture window;

	private PlantSwingView plantSwingView;

	@Mock
	private PlantController plantController;

	@Captor
	private ArgumentCaptor<Plant> plantCaptor;

	private AutoCloseable closeable;

	@Override
	protected void onSetUp() {
		closeable = MockitoAnnotations.openMocks(this);

		GuiActionRunner.execute(() -> {
			plantSwingView = new PlantSwingView();
			plantSwingView.setPlantController(plantController);
			return plantSwingView;
		});

		window = new FrameFixture(robot(), plantSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() throws Exception {
		closeable.close();
	}

	@Test
	@GUITest
	public void testControlsInitialStates() {
		window.label(JLabelMatcher.withText("id"));
		window.textBox("idTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("name"));
		window.textBox("nameTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("location"));
		window.textBox("locationTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("watering interval"));
		window.textBox("wateringIntervalTextBox").requireEnabled();

		window.label(JLabelMatcher.withText("last watered date"));
		window.textBox("lastWateredDateTextBox").requireEnabled();

		window.button(JButtonMatcher.withText("Add")).requireDisabled();

		assertThat(window.list("plantList").contents()).isEmpty();

		window.button(JButtonMatcher.withText("Delete Selected")).requireDisabled();

		assertThat(window.label("errorMessageLabel").text()).isEqualTo(" ");
	}

	@Test
	@GUITest
	public void testWhenAllFieldsAreNonEmptyThenAddButtonShouldBeEnabled() {
		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-03");

		assertThat(window.button(JButtonMatcher.withText("Add")).isEnabled()).isTrue();
	}

	@Test
	@GUITest
	public void testWhenAnyFieldIsBlankThenAddButtonShouldBeDisabled() {
		JTextComponentFixture idTextBox = window.textBox("idTextBox");

		JTextComponentFixture nameTextBox = window.textBox("nameTextBox");

		JTextComponentFixture locationTextBox = window.textBox("locationTextBox");

		JTextComponentFixture wateringIntervalTextBox = window.textBox("wateringIntervalTextBox");

		JTextComponentFixture lastWateredDateTextBox = window.textBox("lastWateredDateTextBox");

		idTextBox.enterText("P001");
		nameTextBox.enterText("Monstera");
		locationTextBox.enterText("Living Room");
		wateringIntervalTextBox.enterText("7");
		lastWateredDateTextBox.enterText("2000-01-03");

		assertThat(window.button(JButtonMatcher.withText("Add")).isEnabled()).isTrue();

		idTextBox.setText("");
		idTextBox.enterText(" ");

		assertThat(window.button(JButtonMatcher.withText("Add")).isEnabled()).isFalse();

		idTextBox.setText("");
		idTextBox.enterText("P001");

		nameTextBox.setText("");
		nameTextBox.enterText(" ");

		assertThat(window.button(JButtonMatcher.withText("Add")).isEnabled()).isFalse();

		nameTextBox.setText("");
		nameTextBox.enterText("Monstera");

		locationTextBox.setText("");
		locationTextBox.enterText(" ");

		assertThat(window.button(JButtonMatcher.withText("Add")).isEnabled()).isFalse();

		locationTextBox.setText("");
		locationTextBox.enterText("Living Room");

		wateringIntervalTextBox.setText("");
		wateringIntervalTextBox.enterText(" ");

		assertThat(window.button(JButtonMatcher.withText("Add")).isEnabled()).isFalse();

		wateringIntervalTextBox.setText("");
		wateringIntervalTextBox.enterText("7");

		lastWateredDateTextBox.setText("");
		lastWateredDateTextBox.enterText(" ");

		assertThat(window.button(JButtonMatcher.withText("Add")).isEnabled()).isFalse();
	}

	@Test
	@GUITest
	public void testDeleteButtonShouldBeEnabledOnlyWhenAPlantIsSelected() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));

		window.list("plantList").selectItem(0);

		JButtonFixture deleteButton = window.button(JButtonMatcher.withText("Delete Selected"));

		assertThat(deleteButton.isEnabled()).isTrue();

		window.list("plantList").clearSelection();

		assertThat(deleteButton.isEnabled()).isFalse();
	}

	@Test
	@GUITest
	public void testShowAllPlantsShouldAddPlantDescriptionsToTheList() {
		Plant plant1 = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		Plant plant2 = new Plant("P002", "Cactus", "Bedroom", 14, LocalDate.of(2000, 1, 5));

		plantSwingView.showAllPlants(Arrays.asList(plant1, plant2));

		String[] listContents = window.list("plantList").contents();

		assertThat(listContents).containsExactly(plant1.toString(), plant2.toString());
	}

	@Test
	@GUITest
	public void testShowErrorShouldShowTheMessageInTheErrorLabel() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		plantSwingView.showError("error message", plant);

		assertThat(window.label("errorMessageLabel").text()).isEqualTo("error message: " + plant);
	}

	@Test
	@GUITest
	public void testPlantAddedShouldAddThePlantToTheListAndResetTheErrorLabel() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		JLabel errorLabel = window.label("errorMessageLabel").target();

		GuiActionRunner.execute(() -> errorLabel.setText("previous error"));

		plantSwingView.plantAdded(plant);

		String[] listContents = window.list("plantList").contents();

		assertThat(listContents).containsExactly(plant.toString());

		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testPlantRemovedShouldRemoveThePlantFromTheListAndResetTheErrorLabel() {
		Plant plant1 = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		Plant plant2 = new Plant("P002", "Cactus", "Bedroom", 14, LocalDate.of(2000, 1, 5));

		JLabel errorLabel = window.label("errorMessageLabel").target();

		GuiActionRunner.execute(() -> {
			DefaultListModel<Plant> listPlantsModel = plantSwingView.getListPlantsModel();

			listPlantsModel.addElement(plant1);
			listPlantsModel.addElement(plant2);

			errorLabel.setText("previous error");
		});

		plantSwingView.plantRemoved(new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3)));

		String[] listContents = window.list("plantList").contents();

		assertThat(listContents).containsExactly(plant2.toString());

		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testAddButtonShouldDelegateToPlantControllerNewPlant() {
		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-03");

		window.button(JButtonMatcher.withText("Add")).click();

		verify(plantController, timeout(TIMEOUT)).newPlant(plantCaptor.capture());

		Plant capturedPlant = plantCaptor.getValue();

		assertThat(capturedPlant.getId()).isEqualTo("P001");
		assertThat(capturedPlant.getName()).isEqualTo("Monstera");
		assertThat(capturedPlant.getLocation()).isEqualTo("Living Room");
		assertThat(capturedPlant.getWateringIntervalDays()).isEqualTo(7);
		assertThat(capturedPlant.getLastWateredDate()).isEqualTo(LocalDate.of(2000, 1, 3));
	}

	@Test
	@GUITest
	public void testAddButtonShouldDelegateToPlantControllerOutsideEDT() throws Exception {
		CompletableFuture<Boolean> executedOnEdt = new CompletableFuture<>();

		doAnswer(invocation -> {
			executedOnEdt.complete(SwingUtilities.isEventDispatchThread());
			return null;
		}).when(plantController).newPlant(any(Plant.class));

		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-03");

		window.button(JButtonMatcher.withText("Add")).click();

		assertThat(executedOnEdt.get(TIMEOUT, TimeUnit.MILLISECONDS)).isFalse();
	}

	@Test
	@GUITest
	public void testDeleteButtonShouldDelegateToPlantControllerDeletePlant() {
		Plant plant1 = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		Plant plant2 = new Plant("P002", "Cactus", "Bedroom", 14, LocalDate.of(2000, 1, 5));

		GuiActionRunner.execute(() -> {
			DefaultListModel<Plant> listPlantsModel = plantSwingView.getListPlantsModel();

			listPlantsModel.addElement(plant1);
			listPlantsModel.addElement(plant2);
		});

		window.list("plantList").selectItem(1);

		window.button(JButtonMatcher.withText("Delete Selected")).click();

		verify(plantController, timeout(TIMEOUT)).deletePlant(plantCaptor.capture());

		assertThat(plantCaptor.getValue()).isSameAs(plant2);
	}

	@Test
	@GUITest
	public void testDeleteButtonShouldDelegateToPlantControllerOutsideEDT() throws Exception {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		CompletableFuture<Boolean> executedOnEdt = new CompletableFuture<>();

		doAnswer(invocation -> {
			executedOnEdt.complete(SwingUtilities.isEventDispatchThread());
			return null;
		}).when(plantController).deletePlant(any(Plant.class));

		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));

		window.list("plantList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected")).click();

		assertThat(executedOnEdt.get(TIMEOUT, TimeUnit.MILLISECONDS)).isFalse();
	}

	@Test
	@GUITest
	public void testAddButtonShouldShowErrorWhenWateringIntervalIsNotANumber() {
		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("abc");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-03");

		window.button(JButtonMatcher.withText("Add")).click();

		window.label("errorMessageLabel").requireText("Invalid watering interval");

		verifyNoInteractions(plantController);

		assertThat(window.list("plantList").contents()).isEmpty();
	}

	@Test
	@GUITest
	public void testAddButtonShouldShowErrorWhenLastWateredDateIsInvalid() {
		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("invalid-date");

		window.button(JButtonMatcher.withText("Add")).click();

		window.label("errorMessageLabel").requireText("Invalid last watered date");

		verifyNoInteractions(plantController);

		assertThat(window.list("plantList").contents()).isEmpty();
	}

	@Test
	@GUITest
	public void testAddButtonShouldShowErrorWhenWateringIntervalIsZero() {
		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("0");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-03");

		window.button(JButtonMatcher.withText("Add")).click();

		window.label("errorMessageLabel").requireText("Watering interval must be positive");

		verifyNoInteractions(plantController);

		assertThat(window.list("plantList").contents()).isEmpty();
	}

	@Test
	@GUITest
	public void testAddButtonShouldShowErrorWhenWateringIntervalIsNegative() {
		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("-7");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-03");

		window.button(JButtonMatcher.withText("Add")).click();

		window.label("errorMessageLabel").requireText("Watering interval must be positive");

		verifyNoInteractions(plantController);

		assertThat(window.list("plantList").contents()).isEmpty();
	}

	@Test
	@GUITest
	public void testAddButtonShouldShowErrorWhenLastWateredDateIsInTheFuture() {
		LocalDate futureDate = LocalDate.now().plusDays(2);

		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText(futureDate.toString());

		window.button(JButtonMatcher.withText("Add")).click();

		window.label("errorMessageLabel").requireText("Last watered date must not be in the future");

		verifyNoInteractions(plantController);

		assertThat(window.list("plantList").contents()).isEmpty();
	}
}