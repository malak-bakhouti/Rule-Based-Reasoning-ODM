package shop;

import fraude.Client;
import greetings.Person;

public record Customer(Client client, Person person) {
}
