package com.ecosio.messaging;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.ecosio.messaging.helper.HttpClientHelper;
import com.ecosio.messaging.model.Contact;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BaseTest {

  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  protected final String appUnderTestBaseUrl = "http://localhost:18080/contact/";

  /**
   * gets all contacts where parameter <code>firstname</code> is a substring of the contacts firstname
   *
   * @param firstname
   * @return list of all matching contacts
   * @throws IOException
   */
  protected List<Contact> getContactByFirstname(String firstname) throws IOException {

    HttpGet httpGet = new HttpGet(appUnderTestBaseUrl + "firstname/" + firstname);
    return connectionHelper(httpGet);

  }

  /**
   * gets a list of all contacts stored of the app
   *
   * @return list of all contacts
   * @throws IOException
   */
  protected List<Contact> getAllContacts() throws IOException {

    HttpGet httpGet = new HttpGet(appUnderTestBaseUrl + "allContacts");
    return connectionHelper(httpGet);

  }

  /**
   * updates an existing contact
   *
   * @param currentContact contact to be updated
   * @param updatedContact contact to update the existing one to
   * @throws IOException
   */
  protected void updateContact(
      Contact currentContact,
      Contact updatedContact
  ) throws IOException {

    // TODO: implement a method updating a contact
    String updateUrl = appUnderTestBaseUrl + "createOrUpdateContact/" + currentContact.getId();
    log.info("Updating contact {} to {} via POST {}", currentContact, updatedContact, updateUrl);

    HttpPost httpPost = new HttpPost(updateUrl);
    httpPost.setEntity(objectToJsonEntity(updatedContact));

    int responseStatusCode = executeHttpsRequest(httpPost);

    assertThat(responseStatusCode)
          .as("Status code of update request for Contact id %s", currentContact.getId())
          .isEqualTo(200);
  }

  /**
   * serializes an object to a JSON request body
   *
   * @param body object to be sent as request body
   * @return entity with content type application/json
   * @throws IOException
   */
  private StringEntity objectToJsonEntity(Object body) throws IOException {
    String json = OBJECT_MAPPER.writeValueAsString(body);

    return new StringEntity(json, ContentType.APPLICATION_JSON);
  }

  /**
   * executes a request where response body is not needed
   *
   * @param httpRequestBase
   * @return HTTP status code of the response
   * @throws IOException
   */
  private int executeHttpsRequest(HttpRequestBase httpRequestBase) throws IOException {
    try (CloseableHttpClient httpClient = HttpClientHelper.getHttpClientAcceptsAllSslCerts()) {
      try (CloseableHttpResponse response = httpClient.execute(httpRequestBase)) {
        return response.getStatusLine().getStatusCode();
      }
    }
  }

  /**
   * connection helper to abstract the "connection layer" from the "application layer"
   *
   * @param httpRequestBase
   * @return list of contacts based on the request
   * @throws IOException
   */
  private List<Contact> connectionHelper(HttpRequestBase httpRequestBase) throws IOException {

    try (CloseableHttpClient httpClient = HttpClientHelper.getHttpClientAcceptsAllSslCerts()) {
      try {

        ObjectMapper mapper = new ObjectMapper();
        String response = new String(httpClient.execute(httpRequestBase).getEntity().getContent().readAllBytes(), StandardCharsets.UTF_8);
        List<Contact> contacts = mapper.readValue(
            response,
            new TypeReference<List<Contact>>() {}
        );
        return contacts;

      } finally {
        httpRequestBase.releaseConnection();
      }
    }

  }

}
