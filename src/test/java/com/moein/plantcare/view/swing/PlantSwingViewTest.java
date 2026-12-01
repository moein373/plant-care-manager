package com.moein.plantcare.view.swing;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(GUITestRunner.class)
public class PlantSwingViewTest extends AssertJSwingJUnitTestCase {

	private FrameFixture window;

	private PlantSwingView plantSwingView;

	@Override
	protected void onSetUp() {
		GuiActionRunner.execute(() -> {
			plantSwingView = new PlantSwingView();
			return plantSwingView;
		});

		window = new FrameFixture(robot(), plantSwingView);
		window.show();
	}

	@Test
	@GUITest
	public void testControlsInitialStates() {
		window.label(JLabelMatcher.withText("id"));
		window.textBox("idTextBox").requireEnabled();
	}
}