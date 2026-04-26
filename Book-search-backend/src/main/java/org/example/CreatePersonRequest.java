package org.example;

public record CreatePersonRequest(String fullName, Integer age, Long dateOfBirth) {
    public Person toPerson() {
        return new Person(null, age, fullName, dateOfBirth);
    }
}
