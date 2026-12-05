package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.respositories.HistoryRepo;
import com.vbs.demo.respositories.TransactionRepo;
import com.vbs.demo.respositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    HistoryRepo historyRepo;
    @Autowired
    TransactionRepo transactionRepo;
    @PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        return "Registered Successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u)
    {
        User user =userRepo.findByUsername(u.getUsername());
        if(user==null)
        {
            return "User not found";
        }
        if(!u.getPassword().equals(user.getPassword()))
        {
            return "Incorrect password";
        }
        if(!u.getRole().equals(user.getRole()))
        {
            return "Incorrect role";
        }
        return String.valueOf(user.getId()) ;

    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj)
    {
        User user =userRepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User not found"));
        if(obj.getKey().equalsIgnoreCase("name")){
            if(user.getName().equalsIgnoreCase(obj.getValue())) return "Name cannot be same";
            user.setName(obj.getValue());
        }
        else if(obj.getKey().equals("password"))
        {
            if(user.getPassword().equals(obj.getValue()))return"Password cannot be same";
            user.setPassword(obj.getValue());

        }
        else if(obj.getKey().equalsIgnoreCase("email"))
        {
            if(user.getEmail().equalsIgnoreCase(obj.getValue()))return"Email cannot be same";
            User user2=userRepo.findByEmail(obj.getValue());
            if(user2!=null) return "Email already exists";
            user.setEmail(obj.getValue());

        }
        else
        {
            return "Invalid key";
        }
        userRepo.save(user);
        return("Updated successfully");
    }
    @GetMapping("/get-details/{id}")
    public DisplayDto displayDto(@PathVariable int id){
        User user = userRepo.findById(id).orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto dto = new DisplayDto();
        dto.setUsername(user.getUsername());
        dto.setBalance(user.getBalance());

        return dto;
    }
    @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user,@PathVariable int adminId)
    {
        History h1=new History();
        h1.setDescription("Admin"+adminId+"created User"+user.getUsername());
        historyRepo.save(h1);
        userRepo.save(user);

        Transactions t=new Transactions();
        t.setAmount(user.getBalance());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs"+user.getBalance()+"Deposit Sussessful");
        t.setUserId(user.getId());
        transactionRepo.save(t);
        return "User added successfully";
    }

    @GetMapping("/users")
    public List<User>getAllUsers(@RequestParam String sortBy,@RequestParam String order) {
        Sort sort;
        if (order.equalsIgnoreCase("desc"))
        {
            sort=Sort.by(sortBy).descending();
        }
        else {
            sort=Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }

    @GetMapping("/users/{keyword}")
    public List<User> search (@PathVariable String keyword)
    {
        return userRepo.findAllByUsernameContainingIgnoreCaseAndRole(keyword,"customer");

    }
    @DeleteMapping("/delete-user/{userId}/admin/{adminId}")

    public String deleteUser(@PathVariable int userId,@PathVariable int adminId)
    {
        User user=userRepo.findById(userId)
                .orElseThrow(()->new RuntimeException("user not found"));
        if(user.getBalance()>0)
        {
            return "Please empty account to delete";
        }
        History h1=new History();
        h1.setDescription("Admin"+adminId+"deleted User"+user.getUsername());
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User deleted successfully";
    }
    @GetMapping("/histories")
    public List<History> giveHistory()
    {
        return historyRepo.findAll();
    }

}
