package comics.logic;

import java.io.File;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static comics.logic.ComicFileNamesService.Run.DRY_RUN;
import static java.lang.String.format;
import static java.util.regex.Pattern.compile;

public class ComicFileNamesService {

	public enum Run {

		DRY_RUN, LIVE_RUN
	}

	private static final Pattern PATTERN = Pattern.compile("^.");

	public void renameDirectories(File dir, String regex, String replacement, Run runType) {
		renameChildren(dir, regex, replacement, runType, true);
	}
	
	public void renameFiles(File dir, String regex, String replacement, Run runType) {
		renameChildren(dir, regex, replacement, runType, false);
	}
		
	private void renameChildren(
		File dir,
		String regex, 
		String replacement, 
		Run runType, 
		boolean onlyDirectories
	) {
		if (dir == null || !dir.exists() || !dir.isDirectory()) {
			System.out.printf("Directory %s does not exist or it is not a directory%n", dir == null ? "<null>" : dir.getAbsolutePath());
		} else {
			var pattern = Pattern.compile(regex);
			for (var child: Objects.requireNonNull(dir.listFiles())) {
				if (child.isDirectory() == onlyDirectories) {
					var sb = new StringBuilder();
					var matcher = pattern.matcher(child.getName());
					while(matcher.find()) {						
						matcher.appendReplacement(sb, replacement);
					}
					matcher.appendTail(sb);
					if (!child.getName().contentEquals(sb)) {
						if (runType == DRY_RUN) System.out.printf("'%s' would have been renamed to '%s'%n", child.getName(), sb);
						else renameFile(child, sb.toString());
					}
				}
			}
		}
	}
	
	private String replaceNumbers(String baseValue, String patternString, String replacementString) {
		var pattern = Pattern.compile(patternString);
		var matcher = pattern.matcher(baseValue);
		if (matcher.find()) return matcher.replaceFirst(format(replacementString, matcher.group(1), matcher.group(2)));
		else return baseValue;
	}

	private void renameFile(File child, String newName) {
		System.out.printf("Renaming '%s' to '%s'%n", child.getName(), newName);
		var newDir = new File(child.getParentFile(), newName);
		child.renameTo(newDir);
	}

	private String capitalize(String string) {
		return PATTERN.matcher(string).replaceFirst(m -> m.group().toUpperCase());
	}

	private String checkForHyphen(String name, String searchPattern) {
		var ret = name;
		if (compile("[^-] " + searchPattern).matcher(name).find()) {
			var matcher = compile(searchPattern).matcher(name);
			if (matcher.find()) ret = matcher.replaceFirst("- " + matcher.group(1));
		}
		return ret;
	}

	public String normalizeFileName(String fileName) {
		var name = fileName;
		var extension = "";
		if (fileName.contains(".")) {
			int pointIndex = fileName.lastIndexOf('.');
			name = fileName.substring(0, pointIndex).trim();
			extension = "." + fileName.substring(pointIndex + 1).trim().toLowerCase();
		}
		// Remove everything between [], ()
		name = name.replaceAll("\\[[^\\]]*\\]", "").replaceAll("\\([^\\)]*\\)", "");
		// Remove excess blank characters
		name = name.replaceAll("\\s{2,}", " ");
		// Deal with caps
		name = name.toLowerCase();
		name = Arrays.stream(name.replaceAll("\\.", " ").split("\\s+"))
				// Quite unintended - however lib-cli-base brings it
				.map(this::capitalize)
				.collect(Collectors.joining(" ")).trim();
		// Deal with numbers
		// Is this a collection with a limited length (like in: each item has 'X of Y' at the end of the file name)?
		var isLimited = compile("(\\d+) (De|Of) (\\d+)$").matcher(name).find();
		if (isLimited) {
			// Look for x de y, x of y
			name = replaceNumbers(name, "(\\d+) [Dd][Ee] (\\d+)$", "%s de %s");
			name = replaceNumbers(name, "(\\d+) [Oo][Ff] (\\d+)$", "%s of %s");
			// Is there a ' - ' in front of the 'x of y'?
			name = checkForHyphen(name, "(\\d+ de \\d+)$");
			name = checkForHyphen(name, "(\\d+ of \\d+)$");
		} else {
			// Remove '#' in the numbers
			var numberSignMatcher = compile("#(\\d+)$").matcher(name);
			if (numberSignMatcher.find()) {
				name = numberSignMatcher.replaceFirst(numberSignMatcher.group(1));
			}
			// make it sure there is a ' - ' in front of the number
			name = checkForHyphen(name, "(\\d+)$");
		}

		return name + extension;
	}
	
	// Removes unnecessary blanks and camel cases the names
	public void normalizeFiles(File dir, Run runType) {
		if (dir == null || !dir.exists() || !dir.isDirectory()) {
			System.out.printf("Directory %s does not exist or it is not a directory%n", dir == null ? "<null>" : dir.getAbsolutePath());
		} else {
			for (File f: Objects.requireNonNull(dir.listFiles())) {
				var newName = normalizeFileName(f.getName());
				if (runType == Run.LIVE_RUN) renameFile(f, newName);
				else System.out.printf("'%s' would have been renamed to '%s'%n", f.getName(), newName);
			}
		}
	}
}
