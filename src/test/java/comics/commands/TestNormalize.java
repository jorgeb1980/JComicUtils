package comics.commands;

import org.junit.jupiter.api.Assertions;
import test.Sandbox;
import test.sandbox.SandboxTest;

import java.util.Arrays;

import static comics.utils.Tools.assertSameListIgnoringOrder;

public class TestNormalize {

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
        var command = new NormalizeCommand();
        try {
            command.run(sb.getSandbox().toPath());
        } catch (Exception e) { Assertions.fail(e.getMessage()); }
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
    public void testNormalizeFilesDryRun(Sandbox sb) {
        var names = Arrays.asList(
            "josé perez -   Some comic - 1 de 3.cbr",
            "jose pérez  - some comic - 2 of 3 .cbr",
            " jose perez - some comic -  03 de 35.cbr",
            "algo Que no  tiene que ver. trololo",
            "un.nombre.de.-.fichero.muy.estúpido.cbz",
            " ánimo"
        );
        for (var name: names) sb.createResource(name, new byte[0]);
        var command = new NormalizeCommand();
        command.setDryRun(true);
        try {
            command.run(sb.getSandbox().toPath());
        } catch (Exception e) { Assertions.fail(e.getMessage()); }
        assertSameListIgnoringOrder(names, sb.getSandbox().listFiles());
    }
}
