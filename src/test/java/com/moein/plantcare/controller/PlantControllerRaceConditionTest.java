package com.moein.plantcare.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;
import com.moein.plantcare.view.PlantView;

public class PlantControllerRaceConditionTest {

	@Mock
	private PlantRepository plantRepository;

	@Mock
	private PlantView plantView;

	@InjectMocks
	private PlantController plantController;

	private AutoCloseable closeable;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testNewPlantConcurrent() {
		List<Plant> plants = new ArrayList<>();

		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		when(plantRepository.findById(anyString())).thenAnswer(invocation -> plants.stream().findFirst().orElse(null));

		doAnswer(invocation -> {
			plants.add(plant);
			return null;
		}).when(plantRepository).save(any(Plant.class));

		List<Thread> threads = IntStream.range(0, 10).mapToObj(i -> new Thread(() -> plantController.newPlant(plant)))
				.peek(t -> t.start()).collect(Collectors.toList());

		await().atMost(10, TimeUnit.SECONDS).until(() -> threads.stream().noneMatch(t -> t.isAlive()));

		assertThat(plants).containsExactly(plant);
	}

	@Test
	public void testDeletePlantConcurrent() {
		List<Plant> plants = new ArrayList<>();

		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		plants.add(plant);

		when(plantRepository.findById(anyString())).thenAnswer(invocation -> {
			synchronized (plants) {
				return plants.stream().findFirst().orElse(null);
			}
		});

		doAnswer(invocation -> {
			synchronized (plants) {
				plants.remove(plant);
			}
			return null;
		}).when(plantRepository).delete(anyString());

		List<Thread> threads = IntStream.range(0, 10)
				.mapToObj(i -> new Thread(() -> plantController.deletePlant(plant))).peek(t -> t.start())
				.collect(Collectors.toList());

		await().atMost(10, TimeUnit.SECONDS).until(() -> threads.stream().noneMatch(t -> t.isAlive()));

		assertThat(plants).isEmpty();

		verify(plantRepository).delete("P001");
		verify(plantView).plantRemoved(plant);
	}
}