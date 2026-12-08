package com.farevoya.Repository

import com.farevoya.Model.Greeting
import org.springframework.data.jpa.repository.JpaRepository

interface GreetingRepository : JpaRepository<Greeting, Long>
