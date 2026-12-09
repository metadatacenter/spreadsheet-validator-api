package org.metadatacenter.spreadsheetvalidator.validator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableList;
import org.junit.jupiter.api.Test;
import org.metadatacenter.spreadsheetvalidator.*;
import org.metadatacenter.spreadsheetvalidator.domain.ColumnDescription;
import org.metadatacenter.spreadsheetvalidator.domain.PermissibleValue;
import org.metadatacenter.spreadsheetvalidator.domain.ValueType;

import static org.junit.jupiter.api.Assertions.*;

class PermissibleValueValidatorTest {
  private ColumnDescription column(boolean constrained) {
    return ColumnDescription.create("species", "Species", ValueType.STRING, null, null, null,
        false, "", null, null, ImmutableList.of(), constrained);
  }

  private ValidationResult validate(ColumnDescription column, String value) {
    var result = new ValidationResult();
    var context = new ValidatorContext(new RepairClosures(), result,
        new ValidationSettings(GeneralConfig.create("ASCII", "metadata_schema_id")));
    // Empty permissible sets must not invoke a similarity service (no service is installed).
    new PermissibleValueValidator().validateInputValue(value, ValueContext.create("species", 1, column), context);
    return result;
  }

  @Test void declaredEmptyConstraintRejectsArbitraryValuesWhileFreeTextRemainsFree() {
    assertEquals(1, validate(column(true), "anything").getErrorList().size());
    assertTrue(validate(column(false), "anything").getErrorList().isEmpty());
  }

  @Test void schemaRoundTripPreservesEmptyConstraint() throws Exception {
    var mapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.guava.GuavaModule());
    var restored = mapper.readValue(mapper.writeValueAsString(column(true)), ColumnDescription.class);
    assertTrue(restored.isConstrained());
    assertEquals(1, validate(restored, "anything").getErrorList().size());
  }

  @Test void nonemptyValuesCannotBeDisabledByFalseConstraintFlag() {
    var c = ColumnDescription.create("species", "Species", ValueType.STRING, null, null, null,
        false, "", null, null, ImmutableList.of(PermissibleValue.create("human", "http://ex/human")), false);
    assertTrue(c.isConstrained());
    assertTrue(validate(c, "human").getErrorList().isEmpty());
  }
}
