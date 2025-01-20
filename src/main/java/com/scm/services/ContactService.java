package com.scm.services;

import java.util.List;

import com.scm.entities.Contact;

public interface ContactService {

    // save contact
    Contact save(Contact contact);

    // update contact
    Contact update(Contact contact);

    // get contact by id
    Contact getById(String id);

    // get all contacts
    List<Contact> getAll();

    // delete contact
    void delete(String id);

    // search contact
    List<Contact> searchContact(String name, String email, String phoneNumber);

    // get contact by userid

    List<Contact> getByUserId(String userId);

}
