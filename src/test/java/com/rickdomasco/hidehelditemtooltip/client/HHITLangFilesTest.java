package com.rickdomasco.hidehelditemtooltip.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Every translation must have exactly the English keys, with the same number of placeholders. */
class HHITLangFilesTest {
	private static final Pattern PLACEHOLDER = Pattern.compile("%(\\d+\\$)?s");

	private static Path langDirectory() throws URISyntaxException {
		return Path.of(HHITLangFilesTest.class.getResource("/assets/hhitmod/lang/en_us.json").toURI()).getParent();
	}

	private static JsonObject read(Path file) throws IOException {
		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		}
	}

	private static int placeholders(String text) {
		Matcher matcher = PLACEHOLDER.matcher(text);
		int count = 0;
		while (matcher.find())
			count++;
		return count;
	}

	@Test
	void translationsMatchEnglish() throws IOException, URISyntaxException {
		JsonObject english = read(langDirectory().resolve("en_us.json"));
		List<Path> files;
		try (Stream<Path> stream = Files.list(langDirectory())) {
			files = stream.filter(path -> !path.getFileName().toString().equals("en_us.json")).toList();
		}
		assertTrue(files.size() > 1, "translations found");

		for (Path file : files) {
			JsonObject translation = read(file);
			assertEquals(english.keySet(), translation.keySet(), file.getFileName() + " keys");
			for (String key : english.keySet())
				assertEquals(placeholders(english.get(key).getAsString()),
						placeholders(translation.get(key).getAsString()), file.getFileName() + " " + key);
		}
	}
}
