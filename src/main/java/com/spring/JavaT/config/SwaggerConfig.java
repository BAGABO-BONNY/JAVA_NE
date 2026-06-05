package com.spring.JavaT.config;



import io.swagger.v3.oas.annotations.OpenAPIDefinition;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;

import io.swagger.v3.oas.annotations.info.Contact;

import io.swagger.v3.oas.annotations.info.Info;

import io.swagger.v3.oas.annotations.security.SecurityScheme;

import io.swagger.v3.oas.annotations.servers.Server;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.context.annotation.Configuration;



/**

 * OpenAPI / Swagger UI configuration for the Utility Billing System API.

 * Access at: {@code http://localhost:8080/swagger-ui.html}

 */

@Configuration

@OpenAPIDefinition(

        info = @Info(

                title       = "Utility Billing System API",

                version     = "1.0",

                description = """

                        **WASAC / REG Utility Billing System** — postpaid water & electricity billing.



                        ## Exam tasks covered

                        | Task | Module |

                        |------|--------|

                        | **1** | JWT auth, users, roles (ADMIN/OPERATOR/FINANCE/CUSTOMER) |

                        | **2** | Customer & meter management |

                        | **3** | Meter reading capture & validation |

                        | **4** | Tariff configuration (flat/tiered, VAT, penalties, versioning) |

                        | **5** | Payment processing (partial/full, balance sync, PAID status) |

                        | **6** | DB triggers + email notifications on bill/payment |



                        ## Roles

                        | Role | Access |

                        |------|--------|

                        | **ADMIN** | Users, customers, tariffs, meters, full visibility |

                        | **OPERATOR** | Capture meter readings |

                        | **FINANCE** | Generate/approve bills, record payments |

                        | **CUSTOMER** | Self-register; view own bills, meters, notifications |



                        ## Seeded accounts (password: `Admin@1234`)

                        - `admin@javat.com` — ADMIN

                        - `operator@wasac.rw` — OPERATOR

                        - `finance@wasac.rw` — FINANCE

                        - `customer@wasac.rw` — CUSTOMER



                        ## Auth

                        Click **Authorize** and enter: `Bearer <accessToken>` from login.



                        ## End-to-end flow

                        1. Operator captures reading → 2. Finance generates bill →

                        3. DB trigger inserts notification + email sent →

                        4. Finance records payment(s) → 5. Full pay → bill PAID + email sent

                        """,

                contact = @Contact(

                        name  = "Utility Billing System",

                        email = "admin@utilitybilling.local"

                )

        ),

        servers = @Server(url = "http://localhost:8080", description = "Local development"),

        tags = {

                @Tag(name = "Authentication", description = "Task 1: Register (CUSTOMER), login, password reset, email verification"),

                @Tag(name = "User Management", description = "Task 1: Admin lists users, promotes to OPERATOR/FINANCE, ACTIVE/INACTIVE status"),

                @Tag(name = "Customer Management", description = "Task 2: Admin CRUD — national ID, phone, address; inactive blocks billing"),

                @Tag(name = "Meter Management", description = "Task 2: Install meters (WATER/ELECTRICITY), activate/deactivate"),

                @Tag(name = "Meter Readings", description = "Task 3: Operator captures readings — one per meter/month, current > previous"),

                @Tag(name = "Tariff Configuration", description = "Task 4: Versioned tariffs — flat/tiered, VAT, penalties, fixed charges"),

                @Tag(name = "Billing", description = "Task 4/5: Finance generates bills from readings; triggers notification + email"),

                @Tag(name = "Payments", description = "Task 5: Partial/full payments; auto-updates balance; PAID when zero"),

                @Tag(name = "Notifications", description = "Task 6: In-app messages from DB triggers; also delivered via email")

        }

)

@SecurityScheme(

        name         = "bearerAuth",

        type         = SecuritySchemeType.HTTP,

        scheme       = "bearer",

        bearerFormat = "JWT"

)

public class SwaggerConfig {

}

