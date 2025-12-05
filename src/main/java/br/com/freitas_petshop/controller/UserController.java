package br.com.freitas_petshop.controller;

import br.com.freitas_petshop.domain.User;
import br.com.freitas_petshop.dtos.request.UserDTO;
import br.com.freitas_petshop.infra.RestResponse;
import br.com.freitas_petshop.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("user")
public class UserController {

    @Autowired
    UserService service;

    @PostMapping("/save")
    public ResponseEntity<RestResponse<User>> save(@RequestBody @Valid UserDTO dto){
        return service.save(dto);
    }

    @GetMapping
    public ResponseEntity<RestResponse<List<User>>> get(){
        return service.getAll();
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<RestResponse<User>> update(@RequestBody @Valid UserDTO dto, @PathVariable UUID id){
        return service.updateUser(dto, id);
    }

}
