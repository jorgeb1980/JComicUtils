package comics.logic;

import test.Sandbox;
import test.sandbox.SandboxTest;

import java.util.Arrays;

import static comics.logic.ComicFileNamesService.Run.DRY_RUN;
import static comics.logic.ComicFileNamesService.Run.LIVE_RUN;
import static comics.utils.Tools.assertSameListIgnoringOrder;
import static comics.utils.Tools.createChildDirectory;

public class TestComicFileNames {
    

    
    @SandboxTest
    public void testNormalizeFilesDryRun(Sandbox sb) {
		var names = Arrays.asList(
			"josé perez -   Some comic - 1 de 3.cbr",
			"jose pérez  - some comic - 2 of 3 .cbr",
			" jose perez - some comic -  03 de 35.cbr",
			"algo Que no  tiene que ver. trololo",
			"un.nombre.de.-.fichero.muy.estúpido.cbz",
			" ánimo"
		);
		for (String name: names) sb.createResource(name, new byte[0]);
		new ComicFileNamesService().normalizeFiles(sb.getSandbox(), DRY_RUN);
		var expected = Arrays.asList(
			"josé perez -   Some comic - 1 de 3.cbr",
			"jose pérez  - some comic - 2 of 3 .cbr",
			" jose perez - some comic -  03 de 35.cbr",
			"algo Que no  tiene que ver. trololo",
			"un.nombre.de.-.fichero.muy.estúpido.cbz",
			" ánimo"
		);
		assertSameListIgnoringOrder(expected, sb.getSandbox().listFiles());
    }
    
    @SandboxTest
    public void testNormalizeFiles(Sandbox sb) {
		var names = Arrays.asList(
			"josé perez -   Some comic - 1 de 3.cbr",
			"jose pérez  - some comic - 2 of 3 .cbr",
			" jose perez - some comic -  03 de 35.cbr",
			"algo Que no  tiene que ver. trololo",
			"un.nombre.de.-.fichero.muy.estúpido.cbz",
			" ánimo"
		);
		for (var name: names) sb.createResource(name, new byte[0]);
		new ComicFileNamesService().normalizeFiles(sb.getSandbox(), LIVE_RUN);
		var expected = Arrays.asList(
			"José Perez - Some Comic - 1 de 3.cbr",
			"Jose Pérez - Some Comic - 2 of 3.cbr",
			"Jose Perez - Some Comic - 03 de 35.cbr",
			"Algo Que No Tiene Que Ver.trololo",
			"Un Nombre De - Fichero Muy Estúpido.cbz",
			"Ánimo"
		);
		assertSameListIgnoringOrder(expected, sb.getSandbox().listFiles());
    }
    
    
    @SandboxTest
    public void testRenameFiles(Sandbox sb) {
		var names = Arrays.asList(
			"jose perez - some comic - 1 de 3.cbr",
			"jose perez - some comic - 2 de 3.cbr",
			"jose perez - some comic - 3 de 3.cbr",
			"algo que no tiene que ver.trololo"
		);
		for (var name: names) sb.createResource(name, new byte[0]);
		new ComicFileNamesService().renameFiles(sb.getSandbox(), "jose perez - some", "josé pérez - some", LIVE_RUN);
		var expected = Arrays.asList(
			"josé pérez - some comic - 1 de 3.cbr",
			"josé pérez - some comic - 2 de 3.cbr",
			"josé pérez - some comic - 3 de 3.cbr",
			"algo que no tiene que ver.trololo"
		);
		assertSameListIgnoringOrder(expected, sb.getSandbox().listFiles());
    }
	
	@SandboxTest
	public void testRenameDirs(Sandbox sb) {
		var names = Arrays.asList(
			"[some pattern] - something - name1",
			"[some pattern] - something -  name2",
			"[some pattern]  - something - name3",
			"some pattern - unique - name1",
			"other pattern -  whatever - name1",
			"other pattern - whatever -   name2",
			"some Random Directory"
		);
		for (var name: names) createChildDirectory(sb.getSandbox(), name);
		new ComicFileNamesService().renameDirectories(sb.getSandbox(), "\\[some pattern\\]", "trololo", LIVE_RUN);
		var expected = Arrays.asList(
			"trololo - something - name1",
			"trololo - something -  name2",
			"trololo  - something - name3",
			"some pattern - unique - name1",
			"other pattern -  whatever - name1",
			"other pattern - whatever -   name2",
			"some Random Directory"
		);
		assertSameListIgnoringOrder(expected, sb.getSandbox().listFiles());
	}
	
	@SandboxTest
	public void testDryRun(Sandbox sb) {
		var names = Arrays.asList(
			"[some pattern] - something - name1",
			"[some pattern] - something -  name2",
			"[some pattern]  - something - name3",
			"some pattern - unique - name1",
			"other pattern -  whatever - name1",
			"other pattern - whatever -   name2",
			"some Random Directory"
		);
		for (var name: names) createChildDirectory(sb.getSandbox(), name);
		new ComicFileNamesService().renameDirectories(sb.getSandbox(), "\\[some pattern\\]", "trololo", DRY_RUN);
		assertSameListIgnoringOrder(names, sb.getSandbox().listFiles());
	}
}
