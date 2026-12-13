
package com.shopledger.testsupport;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
@ActiveProfiles("mysql-test")
public abstract class AbstractMySqlIntegrationTest {

}
