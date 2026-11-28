package comics.commands;

import org.junit.jupiter.api.Assertions;
import test.Sandbox;
import test.sandbox.SandboxTest;

import java.util.Arrays;

import static comics.commands.RenameCommand.RenameType.DIRECTORIES;
import static comics.commands.RenameCommand.RenameType.FILES;
import static comics.utils.Tools.assertSameListIgnoringOrder;
import static comics.utils.Tools.createChildDirectory;

public class TestRename {

    @SandboxTest
    public void testDryRun(Sandbox sb) {
        var names = Arrays.asList(
            "jose perez - some comic - 1 de 3.cbr",
            "jose perez - some comic - 2 de 3.cbr",
            "jose perez - some comic - 3 de 3.cbr",
            "algo que no tiene que ver.trololo"
        );
        for (var name: names) sb.createResource(name, new byte[0]);
        var command = new RenameCommand();
        command.setPattern("jose perez - some");
        command.setReplaceWith("josé pérez - some");
        command.setDryRun(true);
        try {
            command.run(sb.getSandbox().toPath());
        } catch (Exception e) { Assertions.fail(e.getMessage()); }
        assertSameListIgnoringOrder(names, sb.getSandbox().listFiles());
    }

    @SandboxTest
    public void testRename(Sandbox sb) {
        var names = Arrays.asList(
            "jose perez - some comic - 1 de 3.cbr",
            "jose perez - some comic - 2 de 3.cbr",
            "jose perez - some comic - 3 de 3.cbr",
            "algo que no tiene que ver.trololo"
        );
        for (var name: names) sb.createResource(name, new byte[0]);
        var command = new RenameCommand();
        command.setPattern("jose perez - some");
        command.setReplaceWith("josé pérez - some");
        try {
            command.run(sb.getSandbox().toPath());
        } catch (Exception e) { Assertions.fail(e.getMessage()); }
        var expected = Arrays.asList(
            "josé pérez - some comic - 1 de 3.cbr",
            "josé pérez - some comic - 2 de 3.cbr",
            "josé pérez - some comic - 3 de 3.cbr",
            "algo que no tiene que ver.trololo"
        );
        assertSameListIgnoringOrder(expected, sb.getSandbox().listFiles());
    }

    @SandboxTest
    public void testRenameEmptyReplacement(Sandbox sb) {
        var names = Arrays.asList(
            "jose perez - some comic - 1 de 3.cbr",
            "jose perez - some comic - 2 de 3.cbr",
            "jose perez - some comic - 3 de 3.cbr",
            "algo que no tiene que ver.trololo"
        );
        for (var name: names) sb.createResource(name, new byte[0]);
        var command = new RenameCommand();
        command.setPattern("jose perez - some ");
        try {
            command.run(sb.getSandbox().toPath());
        } catch (Exception e) { Assertions.fail(e.getMessage()); }
        var expected = Arrays.asList(
            "comic - 1 de 3.cbr",
            "comic - 2 de 3.cbr",
            "comic - 3 de 3.cbr",
            "algo que no tiene que ver.trololo"
        );
        assertSameListIgnoringOrder(expected, sb.getSandbox().listFiles());
    }

    @SandboxTest
    public void testRenameDirectoriesNoEffect(Sandbox sb) {
        var names = Arrays.asList(
            "jose perez - some comic - 1 de 3.cbr",
            "jose perez - some comic - 2 de 3.cbr",
            "jose perez - some comic - 3 de 3.cbr",
            "algo que no tiene que ver.trololo"
        );
        for (var name: names) sb.createResource(name, new byte[0]);
        var command = new RenameCommand();
        command.setPattern("jose perez - some");
        command.setReplaceWith("josé pérez - some");
        command.setRenameType(DIRECTORIES);
        try {
            command.run(sb.getSandbox().toPath());
        } catch (Exception e) { Assertions.fail(e.getMessage()); }
        assertSameListIgnoringOrder(names, sb.getSandbox().listFiles());
    }

    @SandboxTest
    public void testRenameDirectories(Sandbox sb) {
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
        var command = new RenameCommand();
        command.setPattern("\\[some pattern\\]");
        command.setReplaceWith("trololo");
        command.setRenameType(DIRECTORIES);
        try {
            command.run(sb.getSandbox().toPath());
        } catch (Exception e) { Assertions.fail(e.getMessage()); }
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
    public void testRenameFilesNoEffect(Sandbox sb) {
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
        var command = new RenameCommand();
        command.setPattern("\\[some pattern\\]");
        command.setReplaceWith("trololo");
        // FILES by defect
        try {
            command.run(sb.getSandbox().toPath());
        } catch (Exception e) { Assertions.fail(e.getMessage()); }
        assertSameListIgnoringOrder(names, sb.getSandbox().listFiles());
    }
}
