package com.churnsight.repository;

import com.churnsight.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para operaciones CRUD de Customer.
 * Extiende JpaRepository que provee métodos como:
 * - save(), findAll(), findById(), deleteById(), etc.
 * 
 * @author ChurnInsight Team
 * @version 1.0
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Buscar cliente por su customerID del CSV
     */
    Optional<Customer> findByCustomerId(String customerId);

    /**
     * Verificar si existe un cliente por customerID
     */
    boolean existsByCustomerId(String customerId);

    /**
     * Buscar todos los clientes que hicieron churn
     */
    List<Customer> findByChurn(String churn);

    /**
     * Contar clientes por tipo de churn
     */
    long countByChurn(String churn);

    /**
     * Buscar clientes por tipo de contrato
     */
    List<Customer> findByContract(String contract);

    /**
     * Buscar clientes con tenure mayor a cierto valor
     */
    List<Customer> findByTenureGreaterThan(Integer tenure);

    /**
     * Consulta personalizada: Obtener estadísticas de churn
     */
    @Query("SELECT c.churn, COUNT(c) FROM Customer c GROUP BY c.churn")
    List<Object[]> getChurnStats();

    /**
     * Consulta personalizada: Clientes de alto riesgo
     * (contrato mes a mes, tenure bajo, sin servicios de seguridad)
     */
    @Query("SELECT c FROM Customer c WHERE c.contract = 'Month-to-month' " +
           "AND c.tenure < 12 AND c.onlineSecurity = 'No'")
    List<Customer> findHighRiskCustomers();
}
