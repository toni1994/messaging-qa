package com.ecosio.messaging;

import com.ecosio.messaging.model.Contact;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

import static org.assertj.core.api.Assertions.assertThat;

// TODO: have a look at all the existing tests (some may need fixing or can be implemented in a
//  better way, you don't have to fix them, but think about why and how you would address these issues)

// TODO: think of a few different tests (including/excluding the ones here) you would implement and why
@Slf4j
public class ContactTest extends BaseTest {

  Contact testContact0 = new Contact(0, "Firstname", "Lastname");
  Contact testContact1 = new Contact(1, "Testa", "Testb");
  Contact testContact2 = new Contact(2, "name", "name");

  @Test
  void checkAllContacts() throws IOException {
    // get all available contacts
    List<Contact> contacts = getAllContacts();

    log.info("all contacts: {}", contacts);

    // check returned list of contacts
    assertThat(contacts)
        .as("All contacts listed")
        .contains(testContact0, testContact1, testContact2);

  }

  @Test
  void updateContact() throws IOException {

    // get specific contact
    List<Contact> contactsBefore = getContactByFirstname("Testa");

    assertThat(contactsBefore.size())
        .as("number of contacts before update")
        .isOne();

    // update previously retrieved contact to this
    Contact updatedContact = new Contact(
        contactsBefore.get(0).getId(),
        "abc",
        "def"
    );

    log.info("");

    // TODO: implement remaining testcase
    updateContact(contactsBefore.getFirst(), updatedContact);

    List<Contact> contactsAfter = getContactByFirstname("abc");

    assertThat(contactsAfter.size())
          .as("Number of contacts after update")
          .isOne();

    assertThat(contactsAfter).containsExactly(updatedContact);
  }

  @Test
  void getContactByFirstname() throws IOException {
    // TODO: get ALL contacts with the string "name" in it and add assertions
    List<Contact> contactsWithSpecificFirstname= getContactByFirstname("name");

    log.info("Contacts with 'name' in firstname: {}", contactsWithSpecificFirstname);

    // Wrong application implementation, therefor this test case should fail
    assertThat(contactsWithSpecificFirstname)
          .as("all contacts with 'name' in firstname")
          .containsExactlyInAnyOrder(testContact0, testContact2);
  }

}
