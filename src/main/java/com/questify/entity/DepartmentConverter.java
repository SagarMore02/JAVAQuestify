package com.questify.entity;

import com.questify.enums.Department;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DepartmentConverter implements AttributeConverter<Department, String> {

    @Override
    public String convertToDatabaseColumn(Department attr) {
        return attr == null ? null : attr.getValue();
    }

    @Override
    public Department convertToEntityAttribute(String dbData) {
        return dbData == null ? null : Department.fromValue(dbData);
    }
}
