package com.pluralsight;

import jdk.jfr.DataAmount;
import org.apache.commons.dbcp2.BasicDataSource;

import javax.sql.DataSource;
import javax.sql.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import static org.apache.commons.dbcp2.BasicDataSourceFactory.createDataSource;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class SakilaMoviesApp {

    public static void main(String[] args) {

        DataSource dataSource = createDataSource();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter last name of actor you like: ");
        String lastName = scanner.nextLine().trim();

        searchActorsByLastName(dataSource, lastName);

        System.out.println("\n Enter actors's FIRST name: ");
        String firstName = scanner.nextLine().trim();


        System.out.println("\n Enter actors's LAST name: ");
        String fullLastName = scanner.nextLine().trim();

        listFilmsForActor(dataSource, firstName, fullLastName);

        System.out.println("\nDone. Goodbye!");

    }
    private static DataSource createDataSource(){
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/sakila");
        dataSource.setUsername("root");
        dataSource.setPassword("yearup");

        return dataSource;
    }
    private static void searchActorsByLastName(DataSource dataSource, String lastName){
        String sql = """
                SELECT actor_id, first_name, last_name
                FROM actor
                WHERE last_name = ?
                ORDER BY first_name
                """;

        try(Connection connection = dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setString(1, lastName);

            try(ResultSet resultSet = statement.executeQuery()){
                if (resultSet.next()){
                    System.out.println("\n Actors matching last name" + lastName +":\n");
                    System.out.println("ID | First Name | Last Name");
                    System.out.println("---------------------------");

                    do {
                        int actorId = resultSet.getInt("actor_id");
                        String first = resultSet.getString("first_name");
                        String last = resultSet.getString("last_name");

                        System.out.printf("%3d | %-10s | %-10s%n", actorId, first, last);
                    }while (resultSet.next());
                }else {
                    System.out.println("No actors found with last name " + lastName +".");
                }
            }
        }
        catch (SQLException e){
            System.out.println("Error searching last name"+ e.getMessage());
        }

    }
    private static void listFilmsForActor(DataSource dataSource, String firstName, String lastName){
        String sql = """
            SELECT f.film_id,
                   f.title,
                   f.description,
                   f.release_year,
                   f.length
            FROM film f
            JOIN film_actor fa ON f.film_id = fa.film_id
            JOIN actor a ON a.actor_id = fa.actor_id
            WHERE a.first_name = ?
              AND a.last_name = ?
            ORDER BY f.title
            """;

        try(Connection connection = dataSource.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, firstName);
            statement.setString(2, lastName);

            try(ResultSet resultSet = statement.executeQuery()){
                if (resultSet.next()) {
                    System.out.printf("%nMovies featuring %s %s:%n%n", firstName, lastName);
                    System.out.println("ID  | Title                          | Year | Length");
                    System.out.println("---------------------------------------------------");

                    do {
                        int filmId = resultSet.getInt("film_id");
                        String title = resultSet.getString("title");
                        int year = resultSet.getInt("release_year");
                        int length = resultSet.getInt("length");

                        System.out.printf("%-3d | %-30s | %-4d | %-3d min%n",
                                filmId, title, year, length);
                    } while (resultSet.next());
                } else {
                    System.out.printf("%nNo films found for actor %s %s.%n", firstName, lastName);
                }
            }
        }
        catch (SQLException e){
            throw new RuntimeException();
        }
    }
}