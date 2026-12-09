package org.metadatacenter.spreadsheetvalidator;

import org.junit.jupiter.api.Test;
import org.metadatacenter.artifacts.model.core.ControlledTermField;
import org.metadatacenter.artifacts.model.core.FieldSchemaArtifact;
import org.metadatacenter.artifacts.model.core.TextField;
import org.metadatacenter.artifacts.model.reader.JsonArtifactReader;
import org.metadatacenter.spreadsheetvalidator.thirdparty.TerminologyService;
import java.net.URI;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmptyConstraintSchemaTest {
  @Test void generatedSchemaDistinguishesAnEmptyTerminologyResultFromFreeText() {
    var terminology = mock(TerminologyService.class);
    when(terminology.getOntologyValues(eq("species"), any()))
        .thenReturn(autovalue.shaded.com.google.common.collect.ImmutableList.of());
    var generator = new SpreadsheetSchemaGenerator(new JsonArtifactReader(), terminology);
    var controlled = ControlledTermField.builder().withName("species").withDescription("")
        .withOntologyValueConstraint(URI.create("http://data.bioontology.org/ontologies/EX"), "EX", "Example")
        .build();
    var free = TextField.builder().withName("notes").withDescription("").build();
    var columns = Stream.<FieldSchemaArtifact>of(controlled, free)
        .collect(generator.new ColumnDescriptionCollector());
    assertTrue(columns.get("species").isConstrained());
    assertTrue(columns.get("species").getPermissibleValues().isEmpty());
    assertFalse(columns.get("notes").isConstrained());
    verify(terminology).getOntologyValues(eq("species"), any());
    verifyNoMoreInteractions(terminology);
  }
}
